pluginManagement {
    repositories {
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        val candidateDir = providers.gradleProperty("platformMavenDir").get()
        exclusiveContent {
            forRepository { maven { url = uri(candidateDir) } }
            filter { includeGroup("com.codelabs.platform") }
        }
        mavenCentral()
    }
}

rootProject.name = "codelabs-jvm-consumer"
