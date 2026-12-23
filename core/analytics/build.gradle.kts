import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.koin.compiler)
}

android {
    namespace = "al.bruno.weather.core.analytics"
    compileSdk = 37
    compileSdkMinor = 2

    defaultConfig {
        minSdk = 26
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        consumerProguardFiles("consumer-rules.pro")
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }

    kotlin {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_21)
        }
    }
}

dependencies {
    // Logging types (Logging, LogLevel) are part of this module's public API
    api(project(":core:logging"))

    // Providers
    implementation(platform(libs.com.google.firebase.bom))
    implementation(libs.com.google.firebase.analytics)

    // Koin & Annotations
    implementation(platform(libs.io.koin.bom))
    implementation(libs.io.koin.core)
    implementation(libs.io.koin.annotations)

    testImplementation(libs.junit)
}