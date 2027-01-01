plugins {
    kotlin("jvm") version "2.5.0"
}

kotlin {
    compilerOptions.jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
}
java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

dependencies {
    testImplementation("com.codelabs.platform:billing-core:0.1.14")
    testImplementation("com.codelabs.platform:tool-core:0.1.14")
    testImplementation("com.codelabs.platform:ai-core:0.1.14")
    testImplementation("com.codelabs.platform:analytics-core:0.1.14")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.11.0")
    testImplementation("junit:junit:4.13.2")
}
