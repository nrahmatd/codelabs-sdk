plugins {
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.kotlin.jvm) apply false
}

allprojects {
    group = "com.codelabs.platform"
    version = "0.1.12"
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
