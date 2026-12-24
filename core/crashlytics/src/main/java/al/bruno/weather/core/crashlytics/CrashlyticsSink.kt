package al.bruno.weather.core.crashlytics

import al.bruno.weather.core.logging.LogLevel
import al.bruno.weather.core.logging.LogSink
import com.google.firebase.crashlytics.FirebaseCrashlytics
import org.koin.core.annotation.Single

/**
 * Sends the log to Firebase Crashlytics. Every line is attached to the next report, and an error with an
 * exception is reported by itself, as non-fatal. Crashes are reported without this class.
 *
 * Never log a city, coordinates or a network error: they can tell where someone is, and the address of a
 * weather request holds the API key.
 */
@Single(createdAtStart = false)
class CrashlyticsSink(private val crashlytics: FirebaseCrashlytics) : LogSink {

    override fun log(level: LogLevel, tag: String, message: String, throwable: Throwable?) {
        crashlytics.log("$level/$tag: $message")
        if (level == LogLevel.ERROR && throwable != null) crashlytics.recordException(throwable)
    }
}
