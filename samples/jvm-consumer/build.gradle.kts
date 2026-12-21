plugins {
    kotlin("jvm") version "2.3.21"
}

kotlin {
    compilerOptions.jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
}
java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

dependencies {
    testImplementation("com.codelabs.platform:billing-core:0.1.1")
    testImplementation("com.codelabs.platform:tool-core:0.1.1")
    testImplementation("com.codelabs.platform:ai-core:0.1.1")
    testImplementation("junit:junit:4.13.2")
}
