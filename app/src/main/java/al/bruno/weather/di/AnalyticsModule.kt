package al.bruno.weather.di

import al.bruno.weather.AppProperty
import al.bruno.weather.BuildConfig
import al.bruno.weather.core.analytics.Analytics
import al.bruno.weather.core.analytics.AnalyticsHistory
import al.bruno.weather.core.analytics.InMemoryAnalyticsHistory
import al.bruno.weather.core.analytics.LoggingAnalyticsService
import al.bruno.weather.core.analytics.buildAnalytics
import al.bruno.weather.core.analytics.provider.FirebaseAnalyticsService
import al.bruno.weather.core.crashlytics.CrashlyticsSink
import al.bruno.weather.core.logging.LogLevel
import al.bruno.weather.core.logging.LogcatSink
import al.bruno.weather.core.logging.Logging
import al.bruno.weather.core.logging.logging
import org.koin.core.annotation.Configuration
import org.koin.core.annotation.Module
import org.koin.core.annotation.Single

@Module
@Configuration
class AnalyticsModule {

    @Single(createdAtStart = false)
    fun logging(crashlytics: Lazy<CrashlyticsSink>): Logging = logging {
        minLevel = if (BuildConfig.DEBUG) LogLevel.DEBUG else LogLevel.WARN
        sink(LogcatSink)
        if (!BuildConfig.DEBUG) sink(crashlytics.value)
    }

    @Single(createdAtStart = false)
    fun analyticsHistory(): AnalyticsHistory = InMemoryAnalyticsHistory()

    @Single(createdAtStart = false)
    fun analytics(
        appLogging: Logging,
        history: AnalyticsHistory,
        // Lazy, as debug builds don't use it
        firebase: Lazy<FirebaseAnalyticsService>,
    ): Analytics = buildAnalytics {
        logging = appLogging
        if (BuildConfig.DEBUG) {
            // Only to Logcat and the in-memory history, to keep our own testing out of the statistics
            service(LoggingAnalyticsService(appLogging))
            logEvents()
            history(history)
        } else {
            service(firebase.value, isDefault = true)
        }
        properties(AppProperty.APP_VERSION, AppProperty.BUILD_TYPE) {
            mapOf(
                AppProperty.APP_VERSION to BuildConfig.VERSION_NAME,
                AppProperty.BUILD_TYPE to BuildConfig.BUILD_TYPE,
            )
        }
        redaction { !BuildConfig.DEBUG }
    }
}
