# Releasing

Published versions are immutable: never rebuild or overwrite a version that has been released.

1. Set the new version in `build.gradle.kts`, the docs and `samples/jvm-consumer/build.gradle.kts`.
2. Add a `## <version>` section to `CHANGELOG.md`. It becomes the release notes. Call out breaking changes first.
3. Run `./gradlew test lint verifyCapabilityBoundaries publishAllPublicationsToCandidateRepository`.
4. Run the instrumentation tests when `uikit-compose` or `ai-runtime-litertlm` changed.
5. Merge to `main` and wait for CI to pass.
6. Push the tag `v<version>`. The [release workflow](../.github/workflows/release.yml) checks that the tag matches the project version, repeats the tests, builds an independent consumer, and attaches the Maven repository as a zip with its SHA-256 checksum.
