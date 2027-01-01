plugins {
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.kotlin.jvm) apply false
}

allprojects {
    group = "com.codelabs.platform"
    version = "0.1.13"
}

tasks.register("verifyCapabilityBoundaries") {
    val allowedProjectDependencies = mapOf(
        "billing-core" to emptySet(),
        "billing-play" to setOf("billing-core"),
        "tool-core" to emptySet(),
        "ai-core" to emptySet(),
        "ai-runtime-litertlm" to setOf("ai-core"),
        "uikit-compose" to emptySet(),
        "analytics-core" to emptySet(),
        "analytics-firebase" to setOf("analytics-core"),
        "crash-core" to emptySet(),
        "crash-firebase" to setOf("crash-core"),
        "update-play" to emptySet(),
    )
    doLast {
        for ((name, allowed) in allowedProjectDependencies) {
            val module = project(":$name")
            val declared = listOf("api", "implementation").mapNotNull(module.configurations::findByName)
                .flatMap { it.dependencies }
            val joinedProjects = declared.filterIsInstance<ProjectDependency>().map { it.name }.toSet()
            check(joinedProjects == allowed) { "Unexpected project dependency in $name: $joinedProjects" }

            val forbiddenStore = declared.any { it.group == "com.android.billingclient" }
            val forbiddenRuntime = declared.any { it.group == "com.google.ai.edge.litertlm" }
            val forbiddenFirebase = declared.any { it.group == "com.google.firebase" }
            val forbiddenAppUpdate = declared.any { it.group == "com.google.android.play" }
            check(!forbiddenStore || name == "billing-play") { "Unexpected Play dependency in $name" }
            check(!forbiddenRuntime || name == "ai-runtime-litertlm") { "Unexpected native dependency in $name" }
            check(!forbiddenFirebase || name == "analytics-firebase" || name == "crash-firebase") { "Unexpected Firebase dependency in $name" }
            check(!forbiddenAppUpdate || name == "update-play") { "Unexpected Google Play app-update dependency in $name" }
        }
    }
}

val pomDescriptions = mapOf(
    "billing-core" to "Store-neutral purchase models, entitlement resolution and durable lifetime purchase processing",
    "billing-play" to "Google Play Billing adapter for one-time products and subscriptions",
    "tool-core" to "User-triggered execution with shared state, cancellation and time limits",
    "ai-core" to "Inference contracts",
    "ai-runtime-litertlm" to "LiteRT-LM implementation of the inference contracts for Android",
    "uikit-compose" to "Jetpack Compose Material 3 theme and components",
    "analytics-core" to "Analytics contract, GA4 validation and purchase funnel helpers",
    "analytics-firebase" to "Firebase Analytics adapter",
    "crash-core" to "Crash-reporting contract and Crashlytics limit validation",
    "crash-firebase" to "Firebase Crashlytics adapter",
    "update-play" to "Lifecycle-aware Google Play in-app updates",
)

subprojects {
    plugins.withId("maven-publish") {
        extensions.configure<PublishingExtension> {
            publications.withType<MavenPublication>().configureEach {
                pom {
                    name.set(project.name)
                    description.set(pomDescriptions.getValue(project.name))
                    url.set("https://github.com/nrahmatd/codelabs-sdk")
                    licenses {
                        license {
                            name.set("Apache-2.0")
                            url.set("https://www.apache.org/licenses/LICENSE-2.0.txt")
                        }
                    }
                    developers {
                        developer { id.set("nrahmatd") }
                    }
                    scm {
                        url.set("https://github.com/nrahmatd/codelabs-sdk")
                        connection.set("scm:git:https://github.com/nrahmatd/codelabs-sdk.git")
                        developerConnection.set("scm:git:ssh://git@github.com/nrahmatd/codelabs-sdk.git")
                    }
                }
            }
        }
    }
}
