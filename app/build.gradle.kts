import com.android.build.api.dsl.ApkSigningConfig
import com.google.gms.googleservices.GoogleServicesPlugin.MissingGoogleServicesStrategy
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.io.kotzilla)
    alias(libs.plugins.com.google.gms.google.services)
    alias(libs.plugins.com.google.devtools.ksp)
    alias(libs.plugins.koin.compiler)
}

// Not in Git. Holds storeFile, storePassword, keyAlias and keyPassword for each key, as release.storeFile
// or debug.storeFile. Without them the release build is unsigned, and debug uses Android's own debug key.
val keystore = Properties().apply {
    rootProject.file("keystore.properties").takeIf { it.exists() }?.inputStream()?.use(::load)
}

fun ApkSigningConfig.readKey(name: String) {
    fun value(key: String) = keystore.getProperty("$name.$key")?.takeIf { it.isNotBlank() }
    storeFile = file(value("storeFile") ?: return)
    storePassword = value("storePassword")
    keyAlias = value("keyAlias")
    keyPassword = value("keyPassword")
}

android {
    namespace = "al.bruno.weather"
    compileSdk = 37
    compileSdkMinor = 2

    defaultConfig {
        applicationId = "al.bruno.weather"
        minSdk = 26
        targetSdk = 37
        // GitHub Actions passes its run number, so every build for the testers has its own
        versionCode = providers.gradleProperty("buildNumber").map(String::toInt).getOrElse(1)
        versionName = "1.0.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        getByName("debug") { readKey("debug") }
        create("release") { readKey("release") }
    }

    buildTypes {
        release {
            signingConfig = signingConfigs.getByName("release").takeIf { it.storePassword != null }
            isMinifyEnabled = true
            isShrinkResources = true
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

    androidResources {
        // Leaves out library texts in languages the app isn't translated into. Keep in step with
        // AppLanguage and locales_config.xml
        localeFilters += listOf("en", "sq", "de", "es", "fr", "it")
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }
}

// google-services.json is not in Git. Without it the app builds, but sends no analytics
googleServices {
    missingGoogleServicesStrategy = MissingGoogleServicesStrategy.WARN
}

kotzilla {
    composeInstrumentation = true
}
koinCompiler {
    userLogs = true
    debugLogs = false
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.lifecycle.runtime)
    implementation(libs.androidx.activity.compose)
    implementation(libs.com.google.android.material)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)

    implementation(libs.io.coil.compose)
    implementation(libs.io.kotzilla.sdk)
    // Koin & Annotations
    implementation(platform(libs.io.koin.bom))
    implementation(libs.io.koin.compose)
    implementation(libs.io.koin.core)
    implementation(libs.io.koin.annotations)

    implementation(project(":data"))
    implementation(project(":domain"))
    implementation(project(":presentation:weather"))
    implementation(project(":presentation:onboarding"))
    implementation(project(":presentation:settings"))
    implementation(project(":presentation:ui"))
    implementation(project(":core:di"))
    implementation(project(":core:location"))
    implementation(project(":core:language"))
    implementation(project(":core:analytics"))

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)
}