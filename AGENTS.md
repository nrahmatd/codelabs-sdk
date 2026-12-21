# Repository Guidelines

Use Gradle wrapper, version catalog pins and Java 17-compatible artifacts. Run `./gradlew test publishAllPublicationsToCandidateRepository` for a local candidate. The Android adapter uses minSdk 24.

Keep app identities, products, entitlement feature mappings, storage, UI and server policy in their hosts. Keep Play types inside the Android adapter and secrets out of logs, fixtures and artifacts. Changes to grant or acknowledgment behavior require repeatable regression tests. Publishing remotely or modifying live store configuration requires owner approval.
