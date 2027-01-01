# Changelog

## 0.1.14

- `update-play`: require `androidx.fragment` 1.3.6 or newer when Fragment is on the classpath. Play app-update brings 1.0.0, which does not support the Activity Result API. No API changes.
- Attach the Maven repository and its checksum to tagged GitHub releases.
- Run lint and an independent consumer build in CI, and compile the JVM examples from the README.
- Add issue forms, dependency updates and a documented release process.

## 0.1.13

- Packaging and documentation only; no API or behavior changes.
- License the project under Apache-2.0 and add license, developer and SCM metadata to every published POM.
- Add contributor, security and conduct documents, issue and pull request templates, and a CI workflow.

## 0.1.12

- Add pure Kotlin/JVM `crash-core` (`com.codelabs.platform.crash`) with `CrashReporter`, `NoOpCrashReporter`, and `ValidatingCrashReporter` (enforcing Firebase Crashlytics 21.1.1 key, log, and user-ID limits, dropping `CancellationException`, and preserving non-fatal throwables without leaking values).
- Add Android library `crash-firebase` (`com.codelabs.platform.crash.firebase`, minSdk 24) with `FirebaseCrashReporter` wrapping a host-provided `FirebaseCrashlytics` instance, `api` dependency on `firebase-crashlytics` 21.1.1, and an empty manifest.
- Extend `verifyCapabilityBoundaries` so `com.google.firebase` is allowed only in `analytics-firebase` and `crash-firebase`, and `crash-firebase` depends only on `crash-core`.
- Add `docs/crashlytics.md` and link it from `README.md` and `docs/consumer-onboarding.md`.

## 0.1.11

- `update-play`: add two optional `PlayUpdateManager` parameters. `shouldOfferOptionalUpdate` lets the host skip starting a new optional flow, and `onOptionalUpdateDeclined` reports that the user dismissed one. The defaults keep the `0.1.10` behavior. Pass `onRequiredUpdateDeclined` by name: it is no longer the last parameter, so a trailing lambda would bind to `onOptionalUpdateDeclined`.

## 0.1.10

- Add Android library `update-play` (`com.codelabs.platform.update.play`, minSdk 24) with `PlayUpdateManager` supporting flexible and immediate Google Play in-app updates, required-update fallback, resume-in-progress handling, and pure decision helpers tested on JVM.
- Extend `verifyCapabilityBoundaries` so only `update-play` may depend on `com.google.android.play`.
- Add `docs/in-app-update.md` and update current-version docs to `0.1.10`.

## 0.1.9

- Add to `uikit-compose`: `CenteredHeaderBar`, `PlaceholderSearchField`, `ToggleChip`, `SegmentedChoiceRow`, `SelectableListItem`, `ContentDialog` and `LinearLoadingBar`.
- Add Compose instrumentation tests for them. The changes are additive; existing APIs are unchanged and no new strings are needed.

## 0.1.8

- Add controlled `SwitchRow` molecule under `ui.molecules.toggle` with a single 48 dp+ `Role.Switch` toggleable row target, optional description, enabled state, `contentPadding` applied inside the toggle target, semantic Material colors, and light/dark previews.
- Add `LoadingOverlay` molecule under `ui.molecules` reusing `LoadingIndicator`, consuming pointer input over underlying content, exposing polite live-region message semantics, and defaulting to a high-contrast theme background scrim.
- Fix `OtpTextField` to remember one `FocusRequester` per `otpLength`, so a changed length no longer reuses a stale list.
- Add Compose foundation tests for `SwitchRow` and `LoadingOverlay` and update `docs/uikit-compose.md` to version `0.1.8`.

## 0.1.7

- Build with Gradle 9.9.4, AGP 9.5.3 and Kotlin 2.5.0.
- Update Play Billing to 9.2.1, LiteRT-LM to 0.21.0, Compose BOM to 2026.12.00, Lifecycle to 2.11.1, Paging to 3.5.3, Coil to 3.7.0 and kotlinx-coroutines to 1.11.0.
- Read purchased product IDs and auto-renewal from `Purchase.getProductsList()`, replacing the APIs deprecated in Play Billing 9.2.1. Public APIs are unchanged.

## 0.1.6

- Add pure Kotlin/JVM `analytics-core` with `AnalyticsClient`, `NoOpAnalytics`, `ValidatingAnalyticsClient` (enforcing GA4 event, parameter, screen, and user-property rules without leaking values), and Pro funnel helpers (`logPaywallView`, `logPurchaseClick`, `setProStatus`).
- Add Android library `analytics-firebase` (minSdk 24) with `FirebaseAnalyticsClient` wrapping a host-provided `FirebaseAnalytics` instance and an empty manifest.
- Keep existing module APIs and behavior unchanged.

## 0.1.5

- Implement the shared Material 3 color, type and shape systems, adaptive spacing, status colors and a minimum 48 dp touch target.
- Add reusable diagnostic UI atoms, molecules and organisms. Standardize header, checkbox, action and sheet behavior for consuming apps.
- Use the core Material icon artifact and local vectors for the remaining icons.

## 0.1.4

- Add Codelabs helpers for rich text and URI classification. Derive loading shimmer colors from the active Material theme.
- Document foundation tokens and component requirements for the next UI kit iteration.

## 0.1.3

- Add the optional `uikit-compose` AAR with a Material 3 theme, controls, forms, paging, tables and feedback components.

## 0.1.2

- Require a successful durable Lifetime grant write before acknowledging a purchase, including replays after disk write failures.

## 0.1.1 — local candidate

- Update the optional LiteRT-LM runtime to 0.18.1 for the Qwen 2.5 catalog model and build with Kotlin 2.3.21.
- Keep the Billing, tools, and public inference contracts compatible with 0.1.0.

## 0.1.0 — local candidate

- Added the Play Billing transport and non-consumable Lifetime processing. Added typed subscriptions that delegate verification and acknowledgment to the host server.
- Added bounded execution for explicitly triggered tools.
- Added the optional LiteRT-LM runtime and JVM inference contracts. Host apps retain tool policy, model choice, feature entitlements and delivery UI.
