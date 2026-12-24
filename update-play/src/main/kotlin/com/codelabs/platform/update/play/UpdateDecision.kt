package com.codelabs.platform.update.play

import android.app.Activity
import com.google.android.play.core.install.model.ActivityResult as PlayActivityResult
import com.google.android.play.core.install.model.InstallStatus
import com.google.android.play.core.install.model.UpdateAvailability

internal enum class UpdateAction {
    NONE,

    /** The answer depends on the host's policy; ask `isUpdateRequired` and decide again. */
    CHECK_POLICY,
    DELIVER_DOWNLOADED,
    START_FLEXIBLE,
    START_IMMEDIATE,
    RESUME_IMMEDIATE,
}

internal enum class ActiveUpdateFlow {
    FLEXIBLE_OPTIONAL,
    FLEXIBLE_REQUIRED,
    IMMEDIATE,
}

internal enum class FlowResultOutcome {
    COMPLETED,
    REQUIRED_DECLINED,
    OPTIONAL_DISMISSED,
    FAILED_ALLOW_CONTINUE,
    IGNORED,
}

/**
 * Picks the next step for one `AppUpdateInfo`.
 *
 * @param updateRequired the host's verdict, or `null` when it has not been asked yet.
 * @param startNewAllowed `false` when only an existing update may be continued (`onResume`).
 * @param optionalOfferAllowed `false` when the host does not want a new optional flow now.
 */
internal fun selectUpdateAction(
    updateAvailability: Int,
    installStatus: Int,
    updateRequired: Boolean?,
    flexibleAllowed: Boolean,
    immediateAllowed: Boolean,
    startNewAllowed: Boolean,
    flowInFlight: Boolean,
    flowsSuppressed: Boolean,
    flexibleAccepted: Boolean,
    destroyed: Boolean,
    optionalOfferAllowed: Boolean = true,
): UpdateAction {
    if (destroyed) return UpdateAction.NONE
    // Finishing a downloaded update opens no Play flow, so the flow guards below do not apply.
    if (installStatus == InstallStatus.DOWNLOADED) return UpdateAction.DELIVER_DOWNLOADED
    if (flowInFlight || flowsSuppressed) return UpdateAction.NONE
    return when (updateAvailability) {
        // Play reports this for a pending or downloading flexible update too.
        UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS -> when {
            !immediateAllowed || flexibleAccepted -> UpdateAction.NONE
            updateRequired == null -> UpdateAction.CHECK_POLICY
            updateRequired -> UpdateAction.RESUME_IMMEDIATE
            else -> UpdateAction.NONE
        }
        UpdateAvailability.UPDATE_AVAILABLE -> when {
            !startNewAllowed -> UpdateAction.NONE
            !flexibleAllowed && !immediateAllowed -> UpdateAction.NONE
            updateRequired == null -> UpdateAction.CHECK_POLICY
            updateRequired && immediateAllowed -> UpdateAction.START_IMMEDIATE
            flexibleAllowed && (updateRequired || optionalOfferAllowed) -> UpdateAction.START_FLEXIBLE
            else -> UpdateAction.NONE
        }
        else -> UpdateAction.NONE
    }
}

internal fun activeFlowFor(action: UpdateAction, updateRequired: Boolean): ActiveUpdateFlow? =
    when (action) {
        UpdateAction.START_IMMEDIATE, UpdateAction.RESUME_IMMEDIATE -> ActiveUpdateFlow.IMMEDIATE
        UpdateAction.START_FLEXIBLE -> if (updateRequired) {
            ActiveUpdateFlow.FLEXIBLE_REQUIRED
        } else {
            ActiveUpdateFlow.FLEXIBLE_OPTIONAL
        }
        UpdateAction.NONE, UpdateAction.CHECK_POLICY, UpdateAction.DELIVER_DOWNLOADED -> null
    }

internal fun resolveFlowResult(
    activeFlow: ActiveUpdateFlow?,
    resultCode: Int,
): FlowResultOutcome = when {
    resultCode == Activity.RESULT_OK -> FlowResultOutcome.COMPLETED
    resultCode == PlayActivityResult.RESULT_IN_APP_UPDATE_FAILED -> FlowResultOutcome.FAILED_ALLOW_CONTINUE
    resultCode == Activity.RESULT_CANCELED -> when (activeFlow) {
        ActiveUpdateFlow.IMMEDIATE, ActiveUpdateFlow.FLEXIBLE_REQUIRED -> FlowResultOutcome.REQUIRED_DECLINED
        ActiveUpdateFlow.FLEXIBLE_OPTIONAL -> FlowResultOutcome.OPTIONAL_DISMISSED
        null -> FlowResultOutcome.IGNORED
    }
    else -> FlowResultOutcome.IGNORED
}

/**
 * Flow state that lasts for one activity session, including across activity recreation.
 *
 * The constructor arguments are the values saved by the previous activity instance.
 */
internal class UpdateSession(
    restoredFlowName: String? = null,
    flowsSuppressed: Boolean = false,
    flexibleAccepted: Boolean = false,
) {
    var activeFlow: ActiveUpdateFlow? = ActiveUpdateFlow.entries.firstOrNull { it.name == restoredFlowName }
        private set

    /** `true` after a flow failed or was declined; no further flow is started or resumed. */
    var flowsSuppressed: Boolean = flowsSuppressed
        private set

    /** `true` once the player accepted a flexible flow, so its download is left alone. */
    var flexibleAccepted: Boolean = flexibleAccepted
        private set

    var isFlowInFlight: Boolean = activeFlow != null
        private set

    var isAwaitingRestoredResult: Boolean = activeFlow != null
        private set

    fun onFlowStarting(flow: ActiveUpdateFlow) {
        activeFlow = flow
        isFlowInFlight = true
        isAwaitingRestoredResult = false
    }

    fun onFlowNotStarted() {
        activeFlow = null
        isFlowInFlight = false
        flowsSuppressed = true
    }

    fun onFlowResult(resultCode: Int): FlowResultOutcome {
        val finished = activeFlow
        val outcome = resolveFlowResult(finished, resultCode)
        if (resultCode != Activity.RESULT_OK) {
            flowsSuppressed = true
        } else if (finished == ActiveUpdateFlow.FLEXIBLE_OPTIONAL || finished == ActiveUpdateFlow.FLEXIBLE_REQUIRED) {
            flexibleAccepted = true
        }
        activeFlow = null
        isFlowInFlight = false
        isAwaitingRestoredResult = false
        return outcome
    }

    /**
     * Stops a restored flow from blocking later flows when its result never arrives.
     * [activeFlow] is kept so that a late result is still classified correctly.
     *
     * @return `true` when there was a restored flow to release.
     */
    fun releaseRestoredFlow(): Boolean {
        if (!isAwaitingRestoredResult) return false
        isAwaitingRestoredResult = false
        isFlowInFlight = false
        return true
    }
}
