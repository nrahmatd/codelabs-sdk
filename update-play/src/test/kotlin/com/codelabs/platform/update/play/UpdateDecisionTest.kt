package com.codelabs.platform.update.play

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class UpdateDecisionTest {

    // Play / Android integer constants mirrored so pure JVM tests stay free of mocks/Robolectric:
    // UpdateAvailability: UNKNOWN=0, UPDATE_NOT_AVAILABLE=1, UPDATE_AVAILABLE=2, DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS=3
    // InstallStatus: UNKNOWN=0, DOWNLOADING=2, DOWNLOADED=11
    // Activity: RESULT_OK=-1, RESULT_CANCELED=0
    // Play ActivityResult: RESULT_IN_APP_UPDATE_FAILED=1
    private val notAvailable = 1
    private val available = 2
    private val inProgress = 3
    private val statusUnknown = 0
    private val downloading = 2
    private val downloaded = 11
    private val resultOk = -1
    private val resultCanceled = 0
    private val resultFailed = 1

    private fun select(
        availability: Int,
        required: Boolean?,
        installStatus: Int = statusUnknown,
        flexibleAllowed: Boolean = true,
        immediateAllowed: Boolean = true,
        startNewAllowed: Boolean = true,
        flowInFlight: Boolean = false,
        flowsSuppressed: Boolean = false,
        flexibleAccepted: Boolean = false,
        destroyed: Boolean = false,
        optionalOfferAllowed: Boolean = true,
    ) = selectUpdateAction(
        updateAvailability = availability,
        installStatus = installStatus,
        updateRequired = required,
        flexibleAllowed = flexibleAllowed,
        immediateAllowed = immediateAllowed,
        startNewAllowed = startNewAllowed,
        flowInFlight = flowInFlight,
        flowsSuppressed = flowsSuppressed,
        flexibleAccepted = flexibleAccepted,
        destroyed = destroyed,
        optionalOfferAllowed = optionalOfferAllowed,
    )

    @Test
    fun selectUpdateAction_noUpdateOrBlockedStates_returnsNone() {
        assertEquals(UpdateAction.NONE, select(notAvailable, required = null))
        assertEquals(UpdateAction.NONE, select(notAvailable, required = true))
        assertEquals(UpdateAction.NONE, select(available, required = true, flowInFlight = true))
        assertEquals(UpdateAction.NONE, select(available, required = true, destroyed = true))
        assertEquals(UpdateAction.NONE, select(available, required = false, flexibleAllowed = false))
        assertEquals(
            UpdateAction.NONE,
            select(available, required = null, flexibleAllowed = false, immediateAllowed = false),
        )
        assertEquals(UpdateAction.NONE, select(inProgress, required = true, flowInFlight = true))
        assertEquals(UpdateAction.NONE, select(inProgress, required = true, destroyed = true))
    }

    @Test
    fun selectUpdateAction_availableUpdate_asksPolicyThenPicksFlow() {
        assertEquals(UpdateAction.CHECK_POLICY, select(available, required = null))
        assertEquals(UpdateAction.START_FLEXIBLE, select(available, required = false))
        assertEquals(UpdateAction.START_IMMEDIATE, select(available, required = true))
        assertEquals(UpdateAction.START_FLEXIBLE, select(available, required = true, immediateAllowed = false))
    }

    @Test
    fun selectUpdateAction_optionalOfferRefused_startsNoOptionalFlow() {
        assertEquals(UpdateAction.NONE, select(available, required = false, optionalOfferAllowed = false))
        // The host is only asked once the policy is known.
        assertEquals(UpdateAction.CHECK_POLICY, select(available, required = null, optionalOfferAllowed = false))
    }

    @Test
    fun selectUpdateAction_optionalOfferRefused_keepsRequiredAndDownloadedUpdates() {
        assertEquals(
            UpdateAction.START_IMMEDIATE,
            select(available, required = true, optionalOfferAllowed = false),
        )
        assertEquals(
            UpdateAction.START_FLEXIBLE,
            select(available, required = true, immediateAllowed = false, optionalOfferAllowed = false),
        )
        assertEquals(
            UpdateAction.RESUME_IMMEDIATE,
            select(inProgress, required = true, optionalOfferAllowed = false),
        )
        assertEquals(
            UpdateAction.DELIVER_DOWNLOADED,
            select(available, required = false, installStatus = downloaded, optionalOfferAllowed = false),
        )
    }

    @Test
    fun selectUpdateAction_onResume_doesNotStartNewFlow() {
        assertEquals(UpdateAction.NONE, select(available, required = null, startNewAllowed = false))
        assertEquals(UpdateAction.NONE, select(available, required = true, startNewAllowed = false))
        assertEquals(UpdateAction.RESUME_IMMEDIATE, select(inProgress, required = true, startNewAllowed = false))
    }

    @Test
    fun selectUpdateAction_inProgressOptional_leavesDownloadAlone() {
        assertEquals(UpdateAction.CHECK_POLICY, select(inProgress, required = null, installStatus = downloading))
        assertEquals(UpdateAction.NONE, select(inProgress, required = false, installStatus = downloading))
    }

    @Test
    fun selectUpdateAction_inProgressRequired_resumesImmediate() {
        assertEquals(UpdateAction.RESUME_IMMEDIATE, select(inProgress, required = true))
    }

    @Test
    fun selectUpdateAction_inProgressFlexibleFallback_isNotEscalated() {
        assertEquals(UpdateAction.NONE, select(inProgress, required = true, immediateAllowed = false))
        assertEquals(UpdateAction.NONE, select(inProgress, required = null, immediateAllowed = false))
        assertEquals(UpdateAction.NONE, select(inProgress, required = true, flexibleAccepted = true))
    }

    @Test
    fun selectUpdateAction_downloaded_onlyDeliversDownload() {
        for (availability in listOf(available, inProgress)) {
            for (required in listOf(null, false, true)) {
                assertEquals(
                    UpdateAction.DELIVER_DOWNLOADED,
                    select(availability, required, installStatus = downloaded),
                )
            }
        }
        assertEquals(
            UpdateAction.DELIVER_DOWNLOADED,
            select(inProgress, required = true, installStatus = downloaded, flowsSuppressed = true),
        )
        assertEquals(
            UpdateAction.NONE,
            select(inProgress, required = true, installStatus = downloaded, destroyed = true),
        )
    }

    @Test
    fun session_afterFailure_blocksFurtherFlows() {
        val session = UpdateSession()
        session.onFlowStarting(ActiveUpdateFlow.IMMEDIATE)
        assertTrue(session.isFlowInFlight)

        assertEquals(FlowResultOutcome.FAILED_ALLOW_CONTINUE, session.onFlowResult(resultFailed))

        assertFalse(session.isFlowInFlight)
        assertTrue(session.flowsSuppressed)
        assertEquals(
            UpdateAction.NONE,
            select(inProgress, required = true, flowsSuppressed = session.flowsSuppressed),
        )
    }

    @Test
    fun session_afterDecline_blocksFurtherFlows() {
        for (flow in ActiveUpdateFlow.entries) {
            val session = UpdateSession()
            session.onFlowStarting(flow)
            session.onFlowResult(resultCanceled)
            assertTrue(session.flowsSuppressed)
        }
        assertEquals(UpdateAction.NONE, select(available, required = true, flowsSuppressed = true))
    }

    @Test
    fun session_launchFailure_blocksFurtherFlows() {
        val session = UpdateSession()
        session.onFlowStarting(ActiveUpdateFlow.IMMEDIATE)
        session.onFlowNotStarted()

        assertNull(session.activeFlow)
        assertFalse(session.isFlowInFlight)
        assertTrue(session.flowsSuppressed)
    }

    @Test
    fun session_acceptedFlexible_isRemembered() {
        for (flow in listOf(ActiveUpdateFlow.FLEXIBLE_OPTIONAL, ActiveUpdateFlow.FLEXIBLE_REQUIRED)) {
            val session = UpdateSession()
            session.onFlowStarting(flow)
            assertEquals(FlowResultOutcome.COMPLETED, session.onFlowResult(resultOk))
            assertTrue(session.flexibleAccepted)
            assertFalse(session.flowsSuppressed)
        }
        val immediate = UpdateSession()
        immediate.onFlowStarting(ActiveUpdateFlow.IMMEDIATE)
        immediate.onFlowResult(resultOk)
        assertFalse(immediate.flexibleAccepted)
    }

    @Test
    fun session_restoredFlowWithCancel_isStillDeclined() {
        for (flow in listOf(ActiveUpdateFlow.IMMEDIATE, ActiveUpdateFlow.FLEXIBLE_REQUIRED)) {
            val session = UpdateSession(restoredFlowName = flow.name)
            assertTrue(session.isFlowInFlight)
            assertTrue(session.isAwaitingRestoredResult)

            assertEquals(FlowResultOutcome.REQUIRED_DECLINED, session.onFlowResult(resultCanceled))

            assertFalse(session.isFlowInFlight)
            assertFalse(session.isAwaitingRestoredResult)
            assertFalse(session.releaseRestoredFlow())
        }
    }

    @Test
    fun session_restoredFlowWithoutResult_isReleasedButStillClassifiesLateResult() {
        val session = UpdateSession(restoredFlowName = ActiveUpdateFlow.IMMEDIATE.name)

        assertTrue(session.releaseRestoredFlow())

        assertFalse(session.isFlowInFlight)
        assertFalse(session.releaseRestoredFlow())
        assertEquals(FlowResultOutcome.REQUIRED_DECLINED, session.onFlowResult(resultCanceled))
    }

    @Test
    fun session_flowStartedInThisInstance_isNotReleased() {
        val session = UpdateSession()
        session.onFlowStarting(ActiveUpdateFlow.IMMEDIATE)

        assertFalse(session.releaseRestoredFlow())
        assertTrue(session.isFlowInFlight)
    }

    @Test
    fun session_restoresFlags_andIgnoresUnknownFlowName() {
        val session = UpdateSession(restoredFlowName = "GONE", flowsSuppressed = true, flexibleAccepted = true)

        assertNull(session.activeFlow)
        assertFalse(session.isFlowInFlight)
        assertTrue(session.flowsSuppressed)
        assertTrue(session.flexibleAccepted)
    }

    @Test
    fun activeFlowFor_mapsAllActions() {
        assertNull(activeFlowFor(UpdateAction.NONE, updateRequired = false))
        assertNull(activeFlowFor(UpdateAction.CHECK_POLICY, updateRequired = false))
        assertNull(activeFlowFor(UpdateAction.DELIVER_DOWNLOADED, updateRequired = false))
        assertEquals(ActiveUpdateFlow.IMMEDIATE, activeFlowFor(UpdateAction.START_IMMEDIATE, updateRequired = true))
        assertEquals(ActiveUpdateFlow.IMMEDIATE, activeFlowFor(UpdateAction.RESUME_IMMEDIATE, updateRequired = true))
        assertEquals(ActiveUpdateFlow.FLEXIBLE_REQUIRED, activeFlowFor(UpdateAction.START_FLEXIBLE, updateRequired = true))
        assertEquals(ActiveUpdateFlow.FLEXIBLE_OPTIONAL, activeFlowFor(UpdateAction.START_FLEXIBLE, updateRequired = false))
    }

    @Test
    fun resolveFlowResult_handlesEveryBranch() {
        assertEquals(FlowResultOutcome.COMPLETED, resolveFlowResult(ActiveUpdateFlow.IMMEDIATE, resultOk))
        assertEquals(FlowResultOutcome.COMPLETED, resolveFlowResult(ActiveUpdateFlow.FLEXIBLE_OPTIONAL, resultOk))
        assertEquals(FlowResultOutcome.FAILED_ALLOW_CONTINUE, resolveFlowResult(ActiveUpdateFlow.IMMEDIATE, resultFailed))
        assertEquals(FlowResultOutcome.FAILED_ALLOW_CONTINUE, resolveFlowResult(ActiveUpdateFlow.FLEXIBLE_REQUIRED, resultFailed))
        assertEquals(FlowResultOutcome.FAILED_ALLOW_CONTINUE, resolveFlowResult(ActiveUpdateFlow.FLEXIBLE_OPTIONAL, resultFailed))
        assertEquals(FlowResultOutcome.REQUIRED_DECLINED, resolveFlowResult(ActiveUpdateFlow.IMMEDIATE, resultCanceled))
        assertEquals(FlowResultOutcome.REQUIRED_DECLINED, resolveFlowResult(ActiveUpdateFlow.FLEXIBLE_REQUIRED, resultCanceled))
        assertEquals(FlowResultOutcome.OPTIONAL_DISMISSED, resolveFlowResult(ActiveUpdateFlow.FLEXIBLE_OPTIONAL, resultCanceled))
        assertEquals(FlowResultOutcome.IGNORED, resolveFlowResult(null, resultCanceled))
        assertEquals(FlowResultOutcome.IGNORED, resolveFlowResult(ActiveUpdateFlow.IMMEDIATE, 99))
    }
}
