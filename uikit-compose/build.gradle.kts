plugins {
    id("com.android.library")
    alias(libs.plugins.kotlin.compose)
    `maven-publish`
}

android {
    namespace = "com.codelabs.platform.uikit"
    compileSdk {
        version = release(37) {
            minorApiLevel = 2
        }
    }
    resourcePrefix = "codelabs_uikit_"

    defaultConfig {
        minSdk = 24
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures { compose = true }
    publishing { singleVariant("release") }
}

dependencies {
    api(platform(libs.androidx.compose.bom))
    api(libs.androidx.compose.runtime)
    api(libs.androidx.compose.foundation)
    api(libs.androidx.compose.ui)
    api(libs.androidx.compose.material3)
    api(libs.androidx.lifecycle.compose)
    api(libs.androidx.paging.compose)

    implementation(libs.androidx.compose.icons)
    implementation(libs.androidx.compose.preview)
    implementation(libs.coil.compose)
    implementation(libs.coroutines.core)

    androidTestImplementation(libs.androidx.test.junit)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.compose.ui.test)
    androidTestImplementation(libs.androidx.test.espresso)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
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
