# Changelog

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

## 0.1.1

- Update the optional LiteRT-LM runtime to 0.18.1 for the Qwen 2.5 catalog model and build with Kotlin 2.3.21.
- Keep the Billing, tools, and public inference contracts compatible with 0.1.0.

## 0.1.0 — local candidate

- Added the Play Billing transport and non-consumable Lifetime processing. Added typed subscriptions that delegate verification and acknowledgment to the host server.
- Added bounded execution for explicitly triggered tools.
- Added the optional LiteRT-LM runtime and JVM inference contracts. Host apps retain tool policy, model choice, feature entitlements and delivery UI.
