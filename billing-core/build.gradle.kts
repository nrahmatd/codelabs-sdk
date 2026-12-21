plugins {
    `java-library`
    `maven-publish`
    id("org.jetbrains.kotlin.jvm")
}

kotlin {
    compilerOptions.jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

dependencies {
    implementation(libs.coroutines.core)
    testImplementation(libs.coroutines.test)
    testImplementation(libs.junit)
}

publishing {
    publications {
        create<MavenPublication>("library") { from(components["java"]) }
    }
    repositories {
        maven {
            name = "candidate"
            url = uri(rootProject.layout.buildDirectory.dir("candidate-maven"))
        }
    }
}
