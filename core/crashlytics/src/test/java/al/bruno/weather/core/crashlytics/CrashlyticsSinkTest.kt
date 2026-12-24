package al.bruno.weather.core.crashlytics

import al.bruno.weather.core.logging.LogLevel
import com.google.firebase.crashlytics.FirebaseCrashlytics
import io.mockk.confirmVerified
import io.mockk.mockk
import io.mockk.verify
import org.junit.Test

class CrashlyticsSinkTest {

    private val crashlytics = mockk<FirebaseCrashlytics>(relaxed = true)
    private val sink = CrashlyticsSink(crashlytics)
    private val error = IllegalStateException("broken")

    @Test
    fun `an error with an exception is reported`() {
        sink.log(LogLevel.ERROR, "Analytics", "Event failed", error)

        verify { crashlytics.log("ERROR/Analytics: Event failed") }
        verify { crashlytics.recordException(error) }
        confirmVerified(crashlytics)
    }

    @Test
    fun `anything else is only attached to the next report`() {
        sink.log(LogLevel.WARN, "Analytics", "Unknown property", error)
        sink.log(LogLevel.ERROR, "Analytics", "No exception", null)

        verify { crashlytics.log("WARN/Analytics: Unknown property") }
        verify { crashlytics.log("ERROR/Analytics: No exception") }
        confirmVerified(crashlytics)
    }
}
