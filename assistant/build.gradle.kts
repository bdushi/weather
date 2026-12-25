import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.koin.compiler)
}

android {
    namespace = "al.bruno.assistant"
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
    buildFeatures {
        compose = true
        buildConfig = true   // BuildConfig.DEBUG enables the reducer purity check
    }
}

dependencies {
    implementation(project(":core:common"))
    implementation(project(":core:viewmodel"))
    implementation(project(":core:analytics"))
    implementation(project(":presentation:ui"))

    // Koin & Annotations
    implementation(platform(libs.io.koin.bom))
    implementation(libs.io.koin.compose)
    implementation(libs.io.koin.core)
    implementation(libs.io.koin.annotations)

    implementation(libs.io.ktor.client.core)
    implementation(libs.io.ktor.client.cio)
    implementation(libs.io.ktor.client.content.negotiation)
    implementation(libs.io.ktor.client.serialization)
    implementation(libs.org.jetbrains.kotlinx.serialization.json)
    implementation(libs.androidx.datastore.preferences)

    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    debugImplementation(libs.androidx.ui.tooling)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.material.icons)

    testImplementation(libs.junit)
    testImplementation(libs.io.mockk)
    testImplementation(libs.io.ktor.client.mock)
    testImplementation(libs.org.jetbrains.kotlinx.coroutines.test)
}
