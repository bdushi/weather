plugins {
    alias(libs.plugins.weather.android.application)
}

android {
    namespace = "al.bruno.weather"

    defaultConfig {
        applicationId = "al.bruno.weather"
        versionName = "1.0.0"
        buildConfigField("String", "SHOP", "\"${providers.gradleProperty("shop").get()}\"")
        buildConfigField("String", "SERVER_URL", "\"${providers.gradleProperty("serverUrl").get()}\"")
    }

    androidResources {
        // Leaves out library texts in languages the app isn't translated into. Keep in step with
        // AppLanguage and locales_config.xml
        localeFilters += listOf("en", "sq", "de", "es", "fr", "it")
    }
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
    implementation(project(":presentation:weather-model"))
    implementation(project(":presentation:onboarding"))
    implementation(project(":presentation:settings"))
    implementation(project(":presentation:ui"))
    implementation(project(":assistant:data"))
    implementation(project(":assistant:domain"))
    implementation(project(":assistant:presentation"))
    implementation(project(":subscription:data"))
    implementation(project(":subscription:domain"))
    implementation(project(":subscription:presentation"))
    implementation(project(":core:di"))
    implementation(project(":core:location"))
    implementation(project(":core:language"))
    implementation(project(":core:theme"))
    implementation(project(":core:analytics"))
    implementation(project(":core:crashlytics"))

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)
}
