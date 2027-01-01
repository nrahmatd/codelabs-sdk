# Consumer onboarding

## Choose artifacts

| Artifact | Purpose | Pulls Android or native runtime |
| --- | --- | --- |
| `billing-core` | Purchase DTOs, entitlement union and durable Lifetime policy | No |
| `billing-play` | One process-scoped Play Billing client and Activity-bound launch | Android only |
| `tool-core` | Typed, user-initiated execution with cancellation and time limits | No |
| `ai-core` | Inference contracts | No |
| `ai-runtime-litertlm` | LiteRT-LM lifecycle, streamed inference and GPU/CPU choice | Android and JNI |
| `uikit-compose` | [Theme and reusable Compose components](uikit-compose.md) | Android and Compose |
| `analytics-core` | [Analytics contract, GA4 validator, and Pro funnel helpers](analytics.md) | No |
| `analytics-firebase` | [Firebase Analytics adapter wrapping a host-provided instance](analytics.md) | Android and Firebase |
| `crash-core` | [Crash-reporting contract and limit validator](crashlytics.md) | No |
| `crash-firebase` | [Firebase Crashlytics adapter wrapping a host-provided instance](crashlytics.md) | Android and Firebase |
| `update-play` | [Lifecycle-aware Google Play flexible and immediate in-app updates](in-app-update.md) | Android and Play |

Generate a local Maven repository with `./gradlew publishAllPublicationsToCandidateRepository` (`gradlew.bat` on Windows) and point the host at `build/candidate-maven`, as shown in the [README](../README.md#get-it). An independent consumer can build from the published artifacts alone.

For composite development, add `includeBuild("<SDK source directory>")` to the host settings. When the host Android Gradle plugin differs from the SDK default, add `-PcodelabsSdkAgpVersion=<host version>`. Keep normal standalone publication on the SDK default.

The JVM-only sample shows how a product can resolve just the pure artifacts. Run from the SDK root on Windows:

```powershell
.\gradlew.bat -p samples/jvm-consumer "-PplatformMavenDir=<absolute candidate-maven path>" test
```

## Host responsibilities

Declare products, feature IDs, the purchase trust policy, and private persistence in the consuming app. Observe Play state before restoring rights. Only the non-consumable owner calls local acknowledgment. A host that verifies purchases on a server keeps its intents, acknowledgments and verified entitlements there.

Require an explicit user action before running a device-facing utility. Limit concurrency and clamp timeouts. A host still owns permissions, allowed targets, existing probe implementation, and interpretation. Do not expose arbitrary commands to model inputs.

Put the AI runtime AAR only in the host's optional delivery module. Keep domain tools, model catalog, digest verification and private ownership checks in the host. Use `LocalInferenceEngine` for typed inference. A bridge that passes LiteRT tool providers must independently authorize their parameters and scope. Verify the actual runtime on supported devices before exposing a new AI action.

Keep `google-services.json`, the Google Services plugin, the Firebase Crashlytics Gradle plugin, Firebase initialization, manifest privacy flags, ProGuard/R8 source-file attributes, GA4 custom dimensions/metrics, and Google Play linking in each host app. Attach `analytics-firebase` and `crash-firebase` only to release builds and wrap `NoOpAnalytics` / `NoOpCrashReporter` with their validators in debug builds. See [Analytics](analytics.md) and [Crash reporting](crashlytics.md).

Keep update policy (such as Remote Config parameters), user-facing messages, and activity-close behavior in the host app when using `update-play`. See [In-app updates](in-app-update.md).
