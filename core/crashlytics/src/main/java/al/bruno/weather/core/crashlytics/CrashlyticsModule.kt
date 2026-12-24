package al.bruno.weather.core.crashlytics

import com.google.firebase.crashlytics.FirebaseCrashlytics
import org.koin.core.annotation.ComponentScan
import org.koin.core.annotation.Configuration
import org.koin.core.annotation.Module
import org.koin.core.annotation.Single

@Module
@ComponentScan
@Configuration
class CrashlyticsModule {
    @Single(createdAtStart = false)
    fun firebaseCrashlytics(): FirebaseCrashlytics = FirebaseCrashlytics.getInstance()
}
