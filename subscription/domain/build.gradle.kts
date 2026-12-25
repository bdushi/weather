import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.jetbrains.kotlin.jvm)
    alias(libs.plugins.koin.compiler)
}
java {
    sourceCompatibility = JavaVersion.VERSION_21
    targetCompatibility = JavaVersion.VERSION_21
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_21)
    }
}

dependencies {
    implementation(libs.org.jetbrains.kotlinx.coroutines.core)

    // Koin & Annotations
    implementation(platform(libs.io.koin.bom))
    implementation(libs.io.koin.core)
    implementation(libs.io.koin.annotations)
}
