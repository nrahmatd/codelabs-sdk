# Repository Guidelines

Instructions for coding agents and reviewers. Human contributors should start with [CONTRIBUTING.md](CONTRIBUTING.md).

## Layout

Each module is an independent artifact in the Maven group `com.codelabs.platform`. `*-core` modules are pure Kotlin/JVM contracts. Adapters (`billing-play`, `analytics-firebase`, `crash-firebase`, `update-play`, `ai-runtime-litertlm`) hold the vendor dependency. `uikit-compose` stands alone. `samples/jvm-consumer` is a separate build that resolves the published artifacts.

## Commands

```sh
./gradlew test lint verifyCapabilityBoundaries
./gradlew :billing-core:test
./gradlew publishAllPublicationsToCandidateRepository   # writes build/candidate-maven
```

Use the Gradle wrapper, the version catalog and Java 17-compatible artifacts. Android modules use minSdk 24. Do not run `clean`: it deletes `build/candidate-maven`, which local consumers may use. Never republish an existing version.

## Rules

- Keep app identities, products, entitlement feature mappings, storage, UI copy and server policy in the host app.
- Keep vendor types inside their adapter module. `verifyCapabilityBoundaries` enforces the dependency rules.
- Keep secrets, purchase tokens and personal data out of code, logs, fixtures and artifacts.
- Changes to grant or acknowledgment behavior require repeatable regression tests.
- Publishing remotely or modifying live store configuration requires owner approval.

## Review guidelines

- Treat these as blocking: acknowledging a purchase before its grant is stored durably, granting access from unverified data, swallowing `CancellationException`, logging sensitive values, and a vendor type leaking into a `*-core` module.
- Flag public API changes that lack a `CHANGELOG.md` entry, and guard Android APIs above level 24.
- Ask for a test that fails without the change for every bug fix.
