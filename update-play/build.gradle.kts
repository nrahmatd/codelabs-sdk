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
