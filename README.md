# Codelabs Android Platform

Select the artifacts a host uses. `billing-core` holds store-neutral purchase contracts and durable Lifetime processing. `billing-play` adapts Google Play Billing 9.2.1 for one-time products and subscriptions. The host owns product catalogs, access policy, UI and its verification policy.

Supply an Activity only when starting checkout. A host can acknowledge Lifetime purchases locally or verify purchases on its own server.

Client-only non-consumable hosts can use `queryVerifiedInApp` with a `GooglePlayPurchaseSignatureVerifier` initialized from the app's Play Console licensing public key. Callbacks can trigger a refresh. Apply the durable processor to the signed ownership query after checking the app and product binding. Preserve cached ownership on failed queries and recheck when Play becomes available.

`tool-core` handles explicit user-authorized execution, shared state, cancellation and deadlines. `ai-core` defines inference contracts. Place `ai-runtime-litertlm` only in an optional Android runtime module. The consuming app manages models, device constraints and domain tools.

`uikit-compose` is an optional Jetpack Compose Material 3 library. It provides reusable controls, layout and feedback components with host-configurable colors, typography and dimensions. See [UI kit integration](docs/uikit-compose.md).

`analytics-core` and `analytics-firebase` (since `0.1.6`) provide analytics contracts, GA4 validation, Pro funnel helpers, and an optional Firebase adapter wrapping a host-provided `FirebaseAnalytics` instance. See [Analytics](docs/analytics.md).

`crash-core` and `crash-firebase` (since `0.1.12`) provide crash-reporting contracts, limit validation, and an optional Firebase Crashlytics adapter wrapping a host-provided `FirebaseCrashlytics` instance. See [Crash reporting](docs/crashlytics.md).

`update-play` (since `0.1.10`) provides `PlayUpdateManager`, a lifecycle-aware adapter for Google Play flexible and immediate in-app updates without exposing Play Core types or user-facing strings. See [In-app updates](docs/in-app-update.md).

Run `./gradlew test verifyCapabilityBoundaries publishAllPublicationsToCandidateRepository` or use `gradlew.bat` on Windows. Maven artifacts are written to `build/candidate-maven`. Consumers pin group `com.codelabs.platform`, and can opt into composite development.

[Consumer onboarding](docs/consumer-onboarding.md) · [Analytics](docs/analytics.md) · [Crash reporting](docs/crashlytics.md) · [In-app updates](docs/in-app-update.md) · [Runtime and model delivery](docs/runtime-model-delivery.md)
