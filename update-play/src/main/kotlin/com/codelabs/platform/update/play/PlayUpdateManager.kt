package com.codelabs.platform.update.play

import android.content.IntentSender
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.result.ActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import com.google.android.play.core.appupdate.AppUpdateInfo
import com.google.android.play.core.appupdate.AppUpdateManager
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.appupdate.AppUpdateOptions
import com.google.android.play.core.install.InstallStateUpdatedListener
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.InstallStatus
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/**
 * Coordinates Google Play **flexible** and **immediate** in-app updates without exposing
 * Play Core types or user-facing strings.
 *
 * Important usage notes:
 * - Construct this class in [ComponentActivity.onCreate], after `super.onCreate` and before the
 *   activity reaches `STARTED`, so it can restore its state and register its activity-result
 *   launcher, then add it as a lifecycle observer. Use one instance per activity.
 * - In-app updates only work for builds installed from Google Play; calls stay quiet on
 *   local or sideloaded installs.
 * - After a flow fails or is dismissed, no other flow is started or resumed for the rest of the
 *   activity session. A downloaded flexible update is still delivered.
 * - [isUpdateRequired] is also consulted when resuming an update that is already in progress.
 *   An optional update in progress is left to finish on its own.
 * - Calling `completeUpdate` passed to [onUpdateDownloaded] restarts the app to install the
 *   downloaded flexible update.
 * - [onUpdateDownloaded] can run more than once (for example from both the install listener
 *   and [onResume] when a finished download is detected after returning from background).
 * - [shouldOfferOptionalUpdate] is asked only before starting a new optional flow, never for a
 *   required update or a downloaded one. An error from it counts as `true`.
 * - [onOptionalUpdateDeclined] runs when the user dismisses an optional flow, not when a flow
 *   fails.
 */
class PlayUpdateManager(
    private val activity: ComponentActivity,
    private val isUpdateRequired: suspend () -> Boolean,
    private val onUpdateDownloaded: (completeUpdate: () -> Unit) -> Unit,
    private val onRequiredUpdateDeclined: () -> Unit,
    private val shouldOfferOptionalUpdate: suspend () -> Boolean = { true },
    private val onOptionalUpdateDeclined: () -> Unit = {},
) : DefaultLifecycleObserver {

    private val manager: AppUpdateManager = AppUpdateManagerFactory.create(activity)
    private val session: UpdateSession = restoreSession()
    private val mainHandler = Handler(Looper.getMainLooper())
    private var isDestroyed = false
    private var isDownloaded = false
    private var checkJob: Job? = null

    private val updateLauncher = activity.registerForActivityResult(
        ActivityResultContracts.StartIntentSenderForResult(),
    ) { result: ActivityResult ->
        when (session.onFlowResult(result.resultCode)) {
            FlowResultOutcome.COMPLETED -> Unit
            FlowResultOutcome.REQUIRED_DECLINED -> {
                if (!isDestroyed) onRequiredUpdateDeclined()
            }
            FlowResultOutcome.OPTIONAL_DISMISSED -> {
                Log.d(TAG, "Optional update flow dismissed (resultCode=${result.resultCode})")
                onOptionalUpdateDeclined()
            }
            FlowResultOutcome.FAILED_ALLOW_CONTINUE -> {
                Log.w(TAG, "In-app update failed (resultCode=${result.resultCode}); allowing continue")
            }
            FlowResultOutcome.IGNORED -> {
                Log.d(TAG, "Update flow ended (resultCode=${result.resultCode})")
            }
        }
    }

    private val installListener = InstallStateUpdatedListener { state ->
        if (!isDestroyed && state.installStatus() == InstallStatus.DOWNLOADED) {
            isDownloaded = true
            onUpdateDownloaded { manager.completeUpdate() }
        }
    }

    override fun onCreate(owner: LifecycleOwner) {
        manager.registerListener(installListener)
        checkForUpdate(owner, startNewAllowed = true)
    }

    override fun onResume(owner: LifecycleOwner) {
        if (session.isAwaitingRestoredResult) {
            // A pending result is delivered before onResume. A recreated activity that sits under
            // the Play UI is resumed and paused again in one go, so look once that has settled.
            mainHandler.post {
                if (canProceed() &&
                    owner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED) &&
                    session.releaseRestoredFlow()
                ) {
                    checkForUpdate(owner, startNewAllowed = true)
                }
            }
        }
        checkForUpdate(owner, startNewAllowed = false)
    }

    override fun onDestroy(owner: LifecycleOwner) {
        isDestroyed = true
        checkJob?.cancel()
        checkJob = null
        manager.unregisterListener(installListener)
    }

    private fun checkForUpdate(owner: LifecycleOwner, startNewAllowed: Boolean) {
        manager.appUpdateInfo.addOnSuccessListener { info ->
            when (val action = actionFor(info, updateRequired = null, startNewAllowed)) {
                // Left to onResume, so that a cold start does not deliver it twice.
                UpdateAction.DELIVER_DOWNLOADED -> if (!startNewAllowed) {
                    onUpdateDownloaded { manager.completeUpdate() }
                }
                UpdateAction.CHECK_POLICY -> applyPolicy(owner, info, startNewAllowed)
                else -> launchAction(info, action, updateRequired = false)
            }
        }
    }

    private fun applyPolicy(owner: LifecycleOwner, info: AppUpdateInfo, startNewAllowed: Boolean) {
        if (checkJob?.isActive == true) return
        checkJob = owner.lifecycleScope.launch {
            val required = try {
                isUpdateRequired()
            } catch (ce: CancellationException) {
                throw ce
            } catch (t: Throwable) {
                Log.w(TAG, "isUpdateRequired failed; treating update as optional", t)
                false
            }
            var action = actionFor(info, required, startNewAllowed)
            if (activeFlowFor(action, required) == ActiveUpdateFlow.FLEXIBLE_OPTIONAL) {
                val offerAllowed = isOptionalOfferAllowed()
                // Decide again: the session can change while the host is being asked.
                action = actionFor(info, required, startNewAllowed, offerAllowed)
            }
            launchAction(info, action, required)
        }
    }

    private suspend fun isOptionalOfferAllowed(): Boolean = try {
        shouldOfferOptionalUpdate()
    } catch (ce: CancellationException) {
        throw ce
    } catch (t: Throwable) {
        Log.w(TAG, "shouldOfferOptionalUpdate failed; offering the update", t)
        true
    }

    private fun actionFor(
        info: AppUpdateInfo,
        updateRequired: Boolean?,
        startNewAllowed: Boolean,
        optionalOfferAllowed: Boolean = true,
    ): UpdateAction = selectUpdateAction(
        updateAvailability = info.updateAvailability(),
        // The download can finish while the policy is being asked.
        installStatus = if (isDownloaded) InstallStatus.DOWNLOADED else info.installStatus(),
        updateRequired = updateRequired,
        flexibleAllowed = info.isUpdateTypeAllowed(AppUpdateType.FLEXIBLE),
        immediateAllowed = info.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE),
        startNewAllowed = startNewAllowed,
        flowInFlight = session.isFlowInFlight,
        flowsSuppressed = session.flowsSuppressed,
        flexibleAccepted = session.flexibleAccepted,
        destroyed = !canProceed(),
        optionalOfferAllowed = optionalOfferAllowed,
    )

    private fun launchAction(
        info: AppUpdateInfo,
        action: UpdateAction,
        updateRequired: Boolean,
    ) {
        val nextFlow = activeFlowFor(action, updateRequired) ?: return
        val updateType = if (nextFlow == ActiveUpdateFlow.IMMEDIATE) {
            AppUpdateType.IMMEDIATE
        } else {
            AppUpdateType.FLEXIBLE
        }
        session.onFlowStarting(nextFlow)
        try {
            val started = manager.startUpdateFlowForResult(
                info,
                updateLauncher,
                AppUpdateOptions.newBuilder(updateType).build(),
            )
            if (!started) session.onFlowNotStarted()
        } catch (e: IntentSender.SendIntentException) {
            session.onFlowNotStarted()
            Log.e(TAG, "Failed to launch update flow", e)
        }
    }

    private fun restoreSession(): UpdateSession {
        val registry = activity.savedStateRegistry
        val saved = registry.consumeRestoredStateForKey(STATE_KEY)
        val restored = UpdateSession(
            restoredFlowName = saved?.getString(STATE_ACTIVE_FLOW),
            flowsSuppressed = saved?.getBoolean(STATE_FLOWS_SUPPRESSED) ?: false,
            flexibleAccepted = saved?.getBoolean(STATE_FLEXIBLE_ACCEPTED) ?: false,
        )
        registry.registerSavedStateProvider(STATE_KEY) {
            Bundle().apply {
                putString(STATE_ACTIVE_FLOW, restored.activeFlow?.name)
                putBoolean(STATE_FLOWS_SUPPRESSED, restored.flowsSuppressed)
                putBoolean(STATE_FLEXIBLE_ACCEPTED, restored.flexibleAccepted)
            }
        }
        return restored
    }

    private fun canProceed(): Boolean =
        !isDestroyed && !activity.isDestroyed && !activity.isFinishing

    private companion object {
        const val TAG = "PlayUpdateManager"
        const val STATE_KEY = "com.codelabs.platform.update.play.PlayUpdateManager"
        const val STATE_ACTIVE_FLOW = "activeFlow"
        const val STATE_FLOWS_SUPPRESSED = "flowsSuppressed"
        const val STATE_FLEXIBLE_ACCEPTED = "flexibleAccepted"
    }
}
