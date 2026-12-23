package al.bruno.weather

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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.view.WindowCompat

/** An [AppCompatActivity] for the app language, which AppCompat applies before Android 13. */
class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        drawEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            WeatherTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    val screenModifier = Modifier.padding(innerPadding).consumeWindowInsets(innerPadding)
                    // The onboarding asks for the location, so the weather only starts after it
                    OnboardingRootScreen(modifier = screenModifier) {
                        var showSettings by rememberSaveable { mutableStateOf(false) }
                        Crossfade(targetState = showSettings, label = "settings") { settings ->
                            if (settings) SettingsRootScreen(onClose = { showSettings = false }, modifier = screenModifier)
                            else WeatherRootScreen(onOpenSettings = { showSettings = true }, modifier = screenModifier)
                        }
                    }
                }
            }
        }
    }

    /** Draws behind the system bars, whose icons are dark in light mode and light in dark mode. */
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
