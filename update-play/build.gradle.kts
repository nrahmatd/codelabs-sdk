plugins {
    id("com.android.library")
    `maven-publish`
}

android {
    namespace = "com.codelabs.platform.update.play"
    compileSdk {
        version = release(37) {
            minorApiLevel = 2
        }
    }
    defaultConfig { minSdk = 24 }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    publishing { singleVariant("release") }
}

dependencies {
    api(libs.androidx.activity)
    api(libs.coroutines.core)
    implementation(libs.play.app.update)
    constraints {
        implementation(libs.androidx.fragment) {
            because("app-update brings Fragment 1.0.0, but the Activity Result API needs 1.3.0 or newer")
        }
    }
    testImplementation(libs.junit)
}

publishing {
    publications {
        register<MavenPublication>("release") {
            afterEvaluate { from(components["release"]) }
        }
    }
    repositories {
        maven {
            name = "candidate"
            url = uri(rootProject.layout.buildDirectory.dir("candidate-maven"))
        }
    }
}
