# Contributing

## Setup

Install JDK 17 or newer and the Android SDK (`ANDROID_HOME`, or `sdk.dir` in an untracked `local.properties`). Use the Gradle wrapper. Dependency versions live in `gradle/libs.versions.toml`.

## Tests

```sh
./gradlew test lint verifyCapabilityBoundaries
```

Changes to `uikit-compose` or `ai-runtime-litertlm` also need `connectedDebugAndroidTest` for that module on a device or emulator. Changes to purchase grant or acknowledgment behavior require repeatable regression tests.

## Module boundaries

- Modules depend only on the projects listed in `verifyCapabilityBoundaries` in `build.gradle.kts`.
- Google Play Billing stays in `billing-play`, Firebase in `analytics-firebase` and `crash-firebase`, Play app updates in `update-play`, and LiteRT-LM in `ai-runtime-litertlm`.
- App identities, products, feature mappings, storage, UI copy and server policy belong to the host app.
- Never put secrets, keys or personal data in code, logs, fixtures or artifacts.

## Pull requests

Keep each pull request focused. Describe the change and how you tested it. Update docs and `CHANGELOG.md` for user-visible changes, and call out breaking API changes. Open an issue first for a new module or a large change. Contributions are accepted under the Apache License 2.0.

## Triage and review

- Issues are labeled `bug` or `enhancement`. Bugs in purchase handling, data loss and security come first.
- A bug report needs a module, a version and steps to reproduce. Reports without them may be closed after a request for details.
- Every pull request needs passing CI and a maintainer review before it is merged. Coding agents and reviewers follow [AGENTS.md](AGENTS.md).
- Releases follow [docs/releasing.md](docs/releasing.md).
