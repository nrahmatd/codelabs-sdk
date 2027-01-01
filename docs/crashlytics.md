# Crash reporting

`com.codelabs.platform:crash-core:0.1.13` is a pure Kotlin/JVM library holding `CrashReporter`, `NoOpCrashReporter`, and `ValidatingCrashReporter` under `com.codelabs.platform.crash`. `com.codelabs.platform:crash-firebase:0.1.13` is an Android AAR (minSdk 24) providing `FirebaseCrashReporter` under `com.codelabs.platform.crash.firebase`.

## Add the dependencies

Publish to the SDK's local Maven repository with `./gradlew :crash-core:publishAllPublicationsToCandidateRepository :crash-firebase:publishAllPublicationsToCandidateRepository` (or `.\gradlew.bat` on Windows). Point the consumer at `build/candidate-maven` as described in [consumer onboarding](consumer-onboarding.md).

```kotlin
dependencies {
    implementation("com.codelabs.platform:crash-core:0.1.13")
    releaseImplementation("com.codelabs.platform:crash-firebase:0.1.13")
}
```

`crash-firebase` exposes `firebase-crashlytics` transitively as an `api` dependency so host code referencing `FirebaseCrashlytics` compiles without declaring it separately. A host app's Firebase BoM can select a newer version, but not one older than 21.1.1: a host on an older BoM still gets 21.1.1.

## Per-app Firebase setup

Each host app keeps its own `google-services.json`, applies the Google Services and Firebase Crashlytics Gradle plugins (`com.google.gms.google-services` and `com.google.firebase.crashlytics`), initializes Firebase, and configures ProGuard/R8 mapping uploads. The SDK never ships Firebase configuration, applies those plugins, stores project IDs or API keys, or calls `FirebaseApp.initializeApp`.

- In **release** builds, wrap `FirebaseCrashReporter(Firebase.crashlytics)` in `ValidatingCrashReporter`.
- In **debug** builds, wrap `NoOpCrashReporter` in `ValidatingCrashReporter` and report violations via `Log.w`. Because `crash-firebase` is `releaseImplementation`, debug APKs do not bundle `firebase-crashlytics` and cannot send debug crashes even before an Activity opens.

```kotlin
// release source set
val crashReporter: CrashReporter = ValidatingCrashReporter(
    delegate = FirebaseCrashReporter(Firebase.crashlytics),
    onViolation = {},
)

// debug source set
val crashReporter: CrashReporter = ValidatingCrashReporter(
    delegate = NoOpCrashReporter,
    onViolation = { message -> Log.w("CrashReporter", message) },
)
```

Call `crashReporter.setCollectionEnabled(!BuildConfig.DEBUG)` from `Application.onCreate()` (after `FirebaseApp.initializeApp`) so release collection is configured early for activities, workers, and widgets alike. If a host needs runtime opt-in/opt-out consent, call `setCollectionEnabled(userConsented)` whenever consent changes.

## ProGuard / R8 rules

`crash-firebase` ships an empty `<manifest />` and does not rewrite the host's source-file attributes globally. Keep source file and line-number attributes in the host app's `proguard-rules.pro` so Crashlytics stack traces remain readable:

```proguard
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
```

## Validation rules

`ValidatingCrashReporter` validates calls against `firebase-crashlytics` 21.1.1 limits, reports violations through `onViolation`, and never throws on its own. Violation messages omit custom key values, log messages, exception messages, and user IDs.

- Custom keys support up to **64** entries per batch (`UserMetadata.MAX_ATTRIBUTES`). Keys and string values are limited to **1,024** characters (`UserMetadata.MAX_ATTRIBUTE_SIZE`); keys must not be blank.
- Supported custom key value types are `Boolean`, `Int`, `Long`, finite `Float`, finite `Double`, and `String`. Non-finite floating-point numbers and unsupported types are rejected.
- `setCustomKey` and `setCustomKeys` drop invalid calls. `recordException(throwable, keys)` drops `java.util.concurrent.CancellationException` (which `kotlinx.coroutines.CancellationException` aliases on JVM) so normal cancellations do not pollute non-fatal reports; for all other throwables, invalid or overflow keys are reported and omitted while **still delegating the `Throwable`** so non-fatal exceptions are never lost due to bad metadata.
- `log(message)` rejects blank messages and messages longer than **16,384** characters (a quarter of the 64 KB rolling log buffer in `QueueFileLogStore`).
- `setUserId(userId)` accepts `null` or `""` to clear the user ID, rejects whitespace-only IDs and IDs longer than **1,024** characters.

`FirebaseCrashReporter` applies the same key/type filtering when used without `ValidatingCrashReporter`, safely skipping blank keys, non-finite floats/doubles, and unsupported types.

## Privacy

Never put personal data, IP addresses, hostnames, MAC addresses, SSIDs, device labels, credentials, or auth tokens in crash logs, custom keys, or user IDs. Use only opaque, non-identifying identifiers if calling `setUserId`.

`recordException` sends the messages of the throwable and its causes as is, and `ValidatingCrashReporter` does not inspect them. Exception messages often contain hosts and IP addresses (for example `Failed to connect to /192.168.1.1`). Do not record an exception whose messages may hold the data listed above. Wrap it in an exception with a fixed message and no cause instead.

The `firebase-crashlytics` version brought in by `crash-firebase` supports [heap dump uploads](https://firebase.google.com/docs/crashlytics/debug-oom-and-memory-limiter-errors) (preview, Android 17 / API 37+) for OOM and Memory Limiter issues. A heap dump is a snapshot of the app's memory. Collection is controlled in the Firebase Console ("Enable automatic collection" in the Crashlytics heap dump collection settings). Review your privacy policy and Play Data safety answers before enabling it. After you disable it, devices with cached settings may keep sending for up to 24 hours.
