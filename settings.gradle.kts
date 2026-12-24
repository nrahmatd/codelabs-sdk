pluginManagement {
    val compositeAgp = providers.gradleProperty("codelabsSdkAgpVersion").orNull
    resolutionStrategy.eachPlugin {
        if (requested.id.id == "com.android.library" && compositeAgp != null) {
            useVersion(compositeAgp)
        }
    }
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "codelabs-android-platform"
include(":billing-core", ":billing-play", ":tool-core", ":ai-core", ":ai-runtime-litertlm")
include(":uikit-compose", ":analytics-core", ":analytics-firebase", ":crash-core", ":crash-firebase", ":update-play")
