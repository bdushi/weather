package al.bruno.weather.buildlogic

import com.android.build.api.dsl.ApplicationExtension
import com.google.gms.googleservices.GoogleServicesPlugin.GoogleServicesPluginConfig
import com.google.gms.googleservices.GoogleServicesPlugin.MissingGoogleServicesStrategy
import io.kotzilla.gradle.ext.KotzillaExtension
import org.gradle.api.JavaVersion
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.assign
import org.gradle.kotlin.dsl.configure
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinAndroidProjectExtension
import org.koin.compiler.plugin.KoinGradleExtension

/** How the app is built. What it is (name, version, languages, dependencies) stays in app/build.gradle.kts. */
class AndroidApplicationPlugin : Plugin<Project> {

    override fun apply(target: Project) = with(target) {
        listOf(
            "com.android.application",
            "org.jetbrains.kotlin.plugin.compose",
            "io.kotzilla.kotzilla-plugin",
            "com.google.gms.google-services",
            "com.google.firebase.crashlytics",
            "com.google.devtools.ksp",
            "io.insert-koin.compiler.plugin",
        ).forEach(pluginManager::apply)

        extensions.configure<ApplicationExtension> { configureAndroid(this) }
        extensions.configure<KotlinAndroidProjectExtension> {
            compilerOptions { jvmTarget.set(JvmTarget.JVM_21) }
        }
        // google-services.json is not in Git. Without it the app builds, but sends no analytics or crashes
        extensions.configure<GoogleServicesPluginConfig> {
            missingGoogleServicesStrategy = MissingGoogleServicesStrategy.WARN
        }
        extensions.configure<KotzillaExtension> { composeInstrumentation = true }
        extensions.configure<KoinGradleExtension> {
            userLogs = true
            debugLogs = false
        }
    }

    private fun Project.configureAndroid(android: ApplicationExtension) = with(android) {
        compileSdk = 37
        compileSdkMinor = 2

        defaultConfig {
            minSdk = 26
            targetSdk = 37
            // GitHub Actions passes its run number, so every build for the testers has its own
            versionCode = providers.gradleProperty("buildNumber").map(String::toInt).getOrElse(1)
            testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        }

        val keys = SigningKeys(rootProject)
        signingConfigs {
            getByName("debug") { keys.read("debug", into = this) }
            create("release") { keys.read("release", into = this) }
        }

        buildTypes {
            debug {
                // Its own app, so it can be installed next to the release
                applicationIdSuffix = ".dev"
            }
            release {
                signingConfig = signingConfigs.getByName("release").takeIf { it.storePassword != null }
                isMinifyEnabled = true
                isShrinkResources = true
                proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            }
        }

        compileOptions {
            sourceCompatibility = JavaVersion.VERSION_21
            targetCompatibility = JavaVersion.VERSION_21
        }

        buildFeatures {
            compose = true
            buildConfig = true
        }
    }
}
