package al.bruno.weather

import al.bruno.weather.presentation.onboarding.OnboardingRootScreen
import al.bruno.weather.presentation.settings.SettingsRootScreen
import al.bruno.weather.presentation.ui.theme.WeatherTheme
import al.bruno.weather.presentation.weather.WeatherRootScreen
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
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

/** An [AppCompatActivity] for the app language, which AppCompat applies before Android 13. */
class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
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
}
