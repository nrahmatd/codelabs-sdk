# Analytics

`com.codelabs.platform:analytics-core:0.1.14` is a pure Kotlin/JVM library holding `AnalyticsClient`, `NoOpAnalytics`, `ValidatingAnalyticsClient`, and Pro funnel helpers under `com.codelabs.platform.analytics`. `com.codelabs.platform:analytics-firebase:0.1.14` is an Android AAR (minSdk 24) providing `FirebaseAnalyticsClient` under `com.codelabs.platform.analytics.firebase`.

## Add the dependencies

Publish to the SDK's local Maven repository with `./gradlew :analytics-core:publishAllPublicationsToCandidateRepository :analytics-firebase:publishAllPublicationsToCandidateRepository` (or `.\gradlew.bat` on Windows). Point the consumer at `build/candidate-maven` as described in [consumer onboarding](consumer-onboarding.md).

```kotlin
dependencies {
    implementation("com.codelabs.platform:analytics-core:0.1.14")
    releaseImplementation("com.codelabs.platform:analytics-firebase:0.1.14")
}
```

`analytics-firebase` exposes `firebase-analytics` transitively as an `api` dependency so host code referencing `FirebaseAnalytics` compiles without declaring it separately. A host app may still pin its version using the Firebase BoM.

## Per-app Firebase setup

Each host app keeps its own `google-services.json`, applies the Google Services Gradle plugin, and initializes Firebase. The SDK never ships Firebase configuration, applies the plugin, stores project IDs or API keys, or calls `FirebaseApp.initializeApp`.

- In **release** builds, pass the host's `FirebaseAnalytics` instance to `FirebaseAnalyticsClient`.
- In **debug** builds, wrap `NoOpAnalytics` in `ValidatingAnalyticsClient` and report violations via `Log.w` so invalid events surface during development without sending debug telemetry.

```kotlin
// release source set
val analytics: AnalyticsClient = FirebaseAnalyticsClient(Firebase.analytics)

// debug source set
val analytics: AnalyticsClient = ValidatingAnalyticsClient(
    delegate = NoOpAnalytics,
    onViolation = { message -> Log.w("Analytics", message) },
)
```

## Validation rules

`ValidatingAnalyticsClient` drops invalid calls, reports violations through `onViolation`, and never throws on its own. Violation messages omit parameter values, user-property values, and screen names.

- Event, parameter, and user-property names must match ASCII `[A-Za-z][A-Za-z0-9_]*` (matching the Firebase Android SDK's stricter rule relative to GA4 web documentation) and avoid reserved GA4 prefixes (`_`, `firebase_`, `ga_`, `google_`, `gtag`, plus `query_id` for events) and reserved names.
- Event reserved names match the GA4 mobile (Android and iOS) reserved list plus names blocked by `firebase-analytics` 24.0.0 (`ad_activeview`, `ad_click`, `ad_exposure`, `ad_query`, `ad_reward`, `adunit_exposure`, `app_background`, `app_clear_data`, `app_exception`, `app_install`, `app_remove`, `app_store_refund`, `app_store_subscription_cancel`, `app_store_subscription_convert`, `app_store_subscription_renew`, `app_update`, `app_upgrade`, `dynamic_link_app_open`, `dynamic_link_app_update`, `dynamic_link_first_open`, `error`, `first_open`, `first_visit`, `notification_dismiss`, `notification_foreground`, `notification_open`, `notification_receive`, `notification_send`, `os_update`, `session_start`, `session_start_with_rollout`, `user_engagement`). Standard Firebase events such as `ad_impression` and `view_search_results` are accepted, and `firebase_*` names remain rejected by the prefix rule.
- `currency` is allowed as an event parameter because GA4 only reserves it as a custom dimension or metric name and Firebase defines `FirebaseAnalytics.Param.CURRENCY`.
- `logEvent` rejects `screen_view` (use `logScreen`) and `in_app_purchase` (let Google Play linking record revenue automatically).
- Event parameter values are normalized before delegation: `Int` and `Long` become `Long`, finite `Float` and `Double` become `Double` (non-finite values are rejected), `Boolean` becomes `"true"` or `"false"`, and `String` is length-checked (100 chars standard; 300 for `page_title`, 420 for `page_referrer`, 1000 for `page_location`). Unsupported types drop the entire event.
- `logScreen` rejects blank names and names longer than 100 chars. `setUserProperty` allows `null` to clear a property and enforces max 24-char names and max 36-char non-null values.

`FirebaseAnalyticsClient` applies the same value conversions when used without `ValidatingAnalyticsClient`, skipping non-finite floats/doubles and unsupported types safely.

## Pro funnel helpers

`ProFunnelAnalytics.kt` provides extension helpers on `AnalyticsClient`:

- `logPaywallView(entryPoint, feature = "none")` logs `paywall_view` with `entry_point` and `feature`.
- `logPurchaseClick(entryPoint, feature = "none")` logs `purchase_click` with `entry_point` and `feature`.
- `setProStatus(isPro)` sets user property `is_pro` to `"true"` or `"false"`.

Keep entry-point vocabularies and app-specific events in the host app.

## Screen logging in Compose

For single-activity Compose apps, log screens with `LifecycleResumeEffect(currentRoute)` using fixed route strings rather than class `simpleName`, `toString()` (which R8 obfuscates), or localized UI titles. `FirebaseAnalyticsClient.logScreen` sets both `SCREEN_NAME` and `SCREEN_CLASS`.

## Host manifest settings

`analytics-firebase` ships an empty `<manifest />` with no permissions, permission removals, or `<meta-data>`. Ad-free host apps should configure their own manifest:

```xml
<uses-permission android:name="com.google.android.gms.permission.AD_ID" tools:node="remove" />
<uses-permission android:name="android.permission.ACCESS_ADSERVICES_AD_ID" tools:node="remove" />

<application ...>
    <meta-data
        android:name="google_analytics_automatic_screen_reporting_enabled"
        android:value="false" />
    <meta-data
        android:name="google_analytics_adid_collection_enabled"
        android:value="false" />
</application>
```

## Firebase and GA4 console setup

For each host app:

- Register custom dimensions for `entry_point`, `feature`, `result`, and user property `is_pro`, and a custom metric for `device_count` (or the subset your app emits).
- Link Firebase to Google Play so `in_app_purchase` revenue is collected automatically; never log `in_app_purchase` manually.
- Enable Firebase DebugView when verifying events from release builds.

## Privacy

Never send personal data, IP addresses, hostnames, MAC addresses, SSIDs, device labels, scan or probe targets, or raw error messages in analytics events, screen names, or user properties.
