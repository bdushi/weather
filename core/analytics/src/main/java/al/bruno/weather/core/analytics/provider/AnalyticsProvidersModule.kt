package al.bruno.weather.core.analytics.provider

import android.content.Context
import com.google.firebase.analytics.FirebaseAnalytics
import org.koin.core.annotation.ComponentScan
import org.koin.core.annotation.Configuration
import org.koin.core.annotation.Module
import org.koin.core.annotation.Single

/** The SDK clients the providers in this package need. */
@Module
@ComponentScan
@Configuration
class AnalyticsProvidersModule {
    @Single(createdAtStart = false)
    fun firebaseAnalytics(context: Context): FirebaseAnalytics = FirebaseAnalytics.getInstance(context)
}
