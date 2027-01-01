# In-app updates

`com.codelabs.platform:update-play:0.1.14` is an Android AAR (minSdk 24) wrapping Google Play In-App Updates behind `PlayUpdateManager` under `com.codelabs.platform.update.play`. It exposes no Play Core types and contains no user-facing text or configuration source.

## Add the dependency

Publish to the SDK's local Maven repository with `./gradlew :update-play:publishAllPublicationsToCandidateRepository` (or `.\gradlew.bat` on Windows). Point the consumer at `build/candidate-maven` as described in [consumer onboarding](consumer-onboarding.md).

```kotlin
dependencies {
    implementation("com.codelabs.platform:update-play:0.1.14")
}
```

## Setup and usage

Construct `PlayUpdateManager` inside `ComponentActivity.onCreate`, after `super.onCreate` and **before** the activity reaches `STARTED`, so it can restore its saved state and register its result launcher. Then add it as a lifecycle observer. Use one instance per activity.

```kotlin
override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    lifecycle.addObserver(
        PlayUpdateManager(
            activity = this,
            isUpdateRequired = { updatePolicy.isUpdateRequired() },
            onUpdateDownloaded = { completeUpdate ->
                Toast.makeText(this, "Update downloaded — installing…", Toast.LENGTH_LONG).show()
                completeUpdate()
            },
            onRequiredUpdateDeclined = {
                Toast.makeText(this, "Please update to keep playing", Toast.LENGTH_LONG).show()
                finish()
            },
        ),
    )
}
```

## Flows

- **Optional update (`isUpdateRequired` returns `false`):** starts Play's **flexible** flow when allowed and never blocks. When the download finishes (through the install listener or on a later `onResume`), `onUpdateDownloaded` receives `completeUpdate`, which restarts the app to install the update.
- **Skipping or recording an optional offer:** pass `shouldOfferOptionalUpdate` (default `true`) to decide whether a new optional flow may start, and `onOptionalUpdateDeclined` to learn that the user dismissed one. The first is never asked for a required update and never delays a downloaded one; if it throws, the update is offered (`CancellationException` is rethrown). The second does not run when a flow fails. How long to stay quiet after a decline, and where to store it, is up to the host:

```kotlin
PlayUpdateManager(
    activity = this,
    isUpdateRequired = { updatePolicy.isUpdateRequired() },
    onUpdateDownloaded = { completeUpdate -> showRestartPrompt(completeUpdate) },
    onRequiredUpdateDeclined = { finish() },
    shouldOfferOptionalUpdate = { updatePolicy.mayOfferAgain() },
    onOptionalUpdateDeclined = { updatePolicy.recordDecline() },
)
```

- **Required update (`isUpdateRequired` returns `true`):** starts Play's **immediate** flow when allowed, or falls back to **flexible** if immediate is not allowed.
- **Unavailable update:** if Play reports no available update (offline devices, sideloaded builds, or users outside a staged rollout), the host is never blocked and `isUpdateRequired` is not called.
- **Update in progress:** Play reports `DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS` for immediate updates and for pending or downloading flexible updates. The manager asks `isUpdateRequired` and resumes the immediate flow only when the answer is `true`, immediate is allowed, and the player has not already accepted a flexible flow in this session. Otherwise the download continues untouched.
- **Downloaded update:** only `onUpdateDownloaded` is called, from `onResume` or the install listener. No flow is started.
- **Cancellation and failure:** cancelling a required flow invokes `onRequiredUpdateDeclined`. After any flow is dismissed, fails (`RESULT_IN_APP_UPDATE_FAILED`) or cannot be launched, no other flow is started or resumed for the rest of the activity session. A downloaded update is still delivered. Errors thrown by `isUpdateRequired` fall back to optional (with `CancellationException` rethrown).
- **Activity recreation:** the open flow and the session flags are kept in the activity's saved state, so a result delivered to the new instance is handled as before. If a restored flow has produced no result by the time the activity is in the foreground, the manager stops waiting for it and checks again.

## Caveats

- Only builds installed from Google Play (production or testing tracks) return update info; local and debug installs are no-ops.
- `completeUpdate` restarts the app immediately.
- `onUpdateDownloaded` can be called more than once (install listener and `onResume`).
- No flows are started after the activity is destroyed, and two flows are never opened simultaneously.
- Flow behavior needs verification with a build installed from Google Play (for example internal app sharing). The unit tests cover the decision and session logic only.
