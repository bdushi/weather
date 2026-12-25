package al.bruno.weather

import al.bruno.subscription.presentation.SubscriptionSheet
import al.bruno.weather.core.analytics.Analytics
import al.bruno.weather.core.analytics.invoke
import al.bruno.weather.presentation.onboarding.OnboardingRootScreen
import al.bruno.weather.presentation.settings.SettingsRootScreen
import al.bruno.weather.presentation.ui.theme.WeatherTheme
import al.bruno.weather.presentation.weather.WeatherRootScreen
import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.view.WindowCompat
import org.koin.android.ext.android.inject

internal enum class Screen(val analyticsName: String) { WEATHER("weather"), SETTINGS("settings"), CITY("choose_city") }

/**
 * An [AppCompatActivity] for the app language, which AppCompat applies before Android 13.
 *
 * - [drawEdgeToEdge]: Draws behind the system bars, whose icons are dark in light mode and light in dark mode.
 */
class MainActivity : AppCompatActivity() {

    private val analytics: Analytics by inject()

    override fun onCreate(savedInstanceState: Bundle?) {
        drawEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            WeatherTheme {
                SubscriptionSheet()
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    val screenModifier = Modifier.padding(innerPadding).consumeWindowInsets(innerPadding)
                    // The onboarding asks for the location, so the weather only starts after it
                    OnboardingRootScreen(modifier = screenModifier) {
                        var screen by rememberSaveable { mutableStateOf(Screen.WEATHER) }
                        // Saved, so that rotating the phone doesn't count as another view
                        var viewed by rememberSaveable { mutableStateOf<Screen?>(null) }
                        LaunchedEffect(screen) {
                            if (viewed != screen) analytics(AppAnalyticsEvent.ScreenViewed(screen))
                            viewed = screen
                        }
                        Crossfade(targetState = screen, label = "screen") { shown ->
                            when (shown) {
                                Screen.WEATHER -> WeatherRootScreen(
                                    onOpenSettings = { screen = Screen.SETTINGS },
                                    onChooseCity = { screen = Screen.CITY },
                                    modifier = screenModifier,
                                )
                                Screen.SETTINGS, Screen.CITY -> SettingsRootScreen(
                                    onClose = { screen = Screen.WEATHER },
                                    modifier = screenModifier,
                                    onlyCity = shown == Screen.CITY,
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    private fun drawEdgeToEdge() {
        WindowCompat.enableEdgeToEdge(window)
        val nightMode = resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
        val isLight = nightMode != Configuration.UI_MODE_NIGHT_YES
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = isLight
            isAppearanceLightNavigationBars = isLight
        }
    }
}
