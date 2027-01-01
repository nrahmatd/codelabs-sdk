# Codelabs Android Platform SDK

[![CI](https://github.com/nrahmatd/codelabs-sdk/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/nrahmatd/codelabs-sdk/actions/workflows/ci.yml)
[![License](https://img.shields.io/badge/license-Apache--2.0-blue.svg)](LICENSE)
![minSdk 24](https://img.shields.io/badge/minSdk-24-brightgreen.svg)
![Kotlin 2.5.0](https://img.shields.io/badge/Kotlin-2.5.0-7f52ff.svg)

Small, independent Android and Kotlin/JVM libraries for the parts of an app that are easy to get subtly wrong: Google Play purchases, analytics and crash-reporting limits, in-app updates, bounded tool execution, on-device inference and Compose UI components. Add only the modules you use. Your app keeps its products, access policy, storage, server rules and user-facing copy.

## Why this SDK

- **Purchases survive failures.** A lifetime purchase is stored durably before it is acknowledged, and a failed store query never revokes cached ownership.
- **Telemetry mistakes surface in development.** Validators check names, types and lengths against Firebase limits before a call reaches the vendor SDK, and report violations without leaking values.
- **Vendor code stays at the edge.** Contracts are pure Kotlin/JVM and testable without a device. Play, Firebase and LiteRT-LM each live in their own adapter.
- **Boundaries are enforced.** CI fails when a module gains a dependency it should not have, and builds an independent consumer from the published artifacts.

## Architecture

```mermaid
flowchart TD
    app[Your app: products, policy, storage, copy]
    subgraph adapters [Android adapters]
        bp[billing-play]
        af[analytics-firebase]
        cf[crash-firebase]
        rt[ai-runtime-litertlm]
        up[update-play]
        ui[uikit-compose]
    end
    subgraph contracts [Pure Kotlin/JVM]
        bc[billing-core]
        ac[analytics-core]
        cc[crash-core]
        ai[ai-core]
        tc[tool-core]
    end
    app --> adapters
    app --> contracts
    bp --> bc
    af --> ac
    cf --> cc
    rt --> ai
```

## Modules

| Module | Type | What it does |
| --- | --- | --- |
| `billing-core` | JVM | Store-neutral purchase models, entitlement resolution and durable one-time (lifetime) purchase processing |
| `billing-play` | Android | Google Play Billing 9.2.1 adapter for one-time products and subscriptions |
| `tool-core` | JVM | User-triggered execution with shared state, cancellation and time limits |
| `ai-core` | JVM | Inference contracts |
| `ai-runtime-litertlm` | Android | LiteRT-LM implementation of the inference contracts |
| `analytics-core` | JVM | Analytics contract, GA4 validation and purchase funnel helpers |
| `analytics-firebase` | Android | Firebase Analytics adapter around an instance you provide |
| `crash-core` | JVM | Crash-reporting contract and Crashlytics limit validation |
| `crash-firebase` | Android | Firebase Crashlytics adapter around an instance you provide |
| `uikit-compose` | Android | Jetpack Compose Material 3 theme and components |
| `update-play` | Android | Lifecycle-aware Google Play flexible and immediate in-app updates |

The Maven group is `com.codelabs.platform`.

## Requirements

- JDK 17 or newer. Artifacts target Java 17 bytecode.
- The SDK builds with Gradle 9.9.4 (wrapper included), Android Gradle Plugin 9.5.3 and Kotlin 2.5.0.
- Android modules have `minSdk` 24 and `compileSdk` 37.2. An app that consumes the AARs must compile against at least that SDK.
- An Android SDK, located through `ANDROID_HOME` or `sdk.dir` in an untracked `local.properties`.

## Get it

The SDK is **not** published to Maven Central, JitPack or any other remote repository. Releases on the [Releases page](https://github.com/nrahmatd/codelabs-sdk/releases) attach the Maven repository as `codelabs-sdk-<version>-maven.zip`: extract it and use its path in option 1. Otherwise build from source.

### Option 1: publish to a local Maven directory

```sh
git clone https://github.com/nrahmatd/codelabs-sdk.git
cd codelabs-sdk
./gradlew publishAllPublicationsToCandidateRepository   # Windows: gradlew.bat
```

The artifacts are written to `build/candidate-maven`. In your app's `settings.gradle.kts`:

```kotlin
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        exclusiveContent {
            forRepository { maven { url = uri("/path/to/codelabs-sdk/build/candidate-maven") } }
            filter { includeGroup("com.codelabs.platform") }
        }
    }
}
```

Then declare what you need:

```kotlin
dependencies {
    implementation("com.codelabs.platform:billing-play:0.1.14")
    implementation("com.codelabs.platform:uikit-compose:0.1.14")
}
```

### Option 2: composite build

In your app's `settings.gradle.kts`:

```kotlin
includeBuild("../codelabs-sdk")
```

Gradle then substitutes the `com.codelabs.platform` dependencies with the SDK's source modules. If your app uses a different Android Gradle Plugin version, pass `-PcodelabsSdkAgpVersion=<your version>`.

## Examples

Resolve which features a user has (`billing-core`):

```kotlin
val scope = EntitlementScope(applicationId = "com.example.editor", subject = "local")
val features = EntitlementResolver.features(
    scope = scope,
    alwaysFree = setOf("edit"),
    grants = listOf(FeatureGrant(scope, setOf("export"), GrantState.VERIFIED)),
    trustedTimeMillis = null,
)
// features == setOf("edit", "export")
```

Catch invalid analytics calls during development (`analytics-core`):

```kotlin
val analytics: AnalyticsClient = ValidatingAnalyticsClient(
    delegate = NoOpAnalytics,
    onViolation = { message -> Log.w("Analytics", message) },
)
analytics.logPaywallView(entryPoint = "settings", feature = "export")
```

Run an operation the user asked for, with a deadline (`tool-core`):

```kotlin
val executor = ToolExecutor(parallelism = 2)
val run = executor.start(
    scope = viewModelScope,
    request = ToolRequest("example.com", ToolTrigger.USER),
    timeoutMillis = 5_000,
    permit = { host -> host.isNotBlank() },
    execute = { host -> withContext(Dispatchers.IO) { InetAddress.getByName(host).hostAddress } },
)
// collect run.state (Running, Succeeded, Failed, Denied, TimedOut, Cancelled); run.cancel() stops it
```

Show a button with a loading state (`uikit-compose`):

```kotlin
CodelabsUiKitTheme {
    PrimaryButton(
        text = "Continue",
        loadingText = "Saving",
        isLoading = submitting,
        onClick = onSubmit,
    )
}
```

## Build and test

```sh
./gradlew test lint verifyCapabilityBoundaries
./gradlew publishAllPublicationsToCandidateRepository
```

`verifyCapabilityBoundaries` fails when a module gains a dependency it should not have. Instrumentation tests for `uikit-compose` and `ai-runtime-litertlm` need a device or emulator (`connectedDebugAndroidTest`).

## Documentation

- [Consumer onboarding](docs/consumer-onboarding.md)
- [Analytics](docs/analytics.md)
- [Crash reporting](docs/crashlytics.md)
- [In-app updates](docs/in-app-update.md)
- [Compose UI kit](docs/uikit-compose.md) and [foundation specification](docs/uikit-foundation.md)
- [Runtime and model delivery](docs/runtime-model-delivery.md)
- [Changelog](CHANGELOG.md) and [releasing](docs/releasing.md)
- [Contributing](CONTRIBUTING.md), [Security](SECURITY.md), [Code of conduct](CODE_OF_CONDUCT.md)

## Maintenance

The project is maintained by [@nrahmatd](https://github.com/nrahmatd). Bug reports and pull requests are welcome: see [Contributing](CONTRIBUTING.md) for how issues are triaged and changes reviewed, and [Releasing](docs/releasing.md) for how versions ship.

## Stability

The SDK is pre-1.0. Public APIs can change between releases; the changelog records what changed. Pin an exact version.

## License

[Apache License 2.0](LICENSE). See [NOTICE](NOTICE).
