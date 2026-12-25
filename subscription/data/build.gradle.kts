import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.koin.compiler)
}

android {
    namespace = "al.bruno.subscription.data"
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
    implementation(project(":subscription:domain"))
    implementation(project(":core:common"))

    // Koin & Annotations
    implementation(platform(libs.io.koin.bom))
    implementation(libs.io.koin.core)
    implementation(libs.io.koin.annotations)

    implementation(libs.io.ktor.client.core)
    implementation(libs.io.ktor.client.cio)
    implementation(libs.io.ktor.client.content.negotiation)
    implementation(libs.io.ktor.client.serialization)
    implementation(libs.org.jetbrains.kotlinx.serialization.json)
    implementation(libs.com.android.billing)

    testImplementation(libs.junit)
    testImplementation(libs.io.ktor.client.mock)
    testImplementation(libs.org.jetbrains.kotlinx.coroutines.test)
}
