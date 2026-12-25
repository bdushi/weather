pluginManagement {
    includeBuild("build-logic")
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "weather"
include(":app")
include(":data")
include(":domain")
include(":presentation:ui")
include(":presentation:model")
include(":presentation:weather")
include(":presentation:weather-model")
include(":presentation:onboarding")
include(":presentation:settings")
include(":assistant:data")
include(":assistant:domain")
include(":assistant:presentation")
include(":subscription:data")
include(":subscription:domain")
include(":subscription:presentation")
include(":core:common")
include(":core:common-android")
include(":core:di")
include(":core:viewmodel")
include(":core:analytics")
include(":core:logging")
include(":core:location")
include(":core:language")
include(":core:theme")
include(":core:crashlytics")
