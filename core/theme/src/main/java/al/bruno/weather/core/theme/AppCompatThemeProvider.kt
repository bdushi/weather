package al.bruno.weather.core.theme

import al.bruno.domain.weather.theme.AppTheme
import al.bruno.domain.weather.theme.ThemeProvider
import android.app.UiModeManager
import android.content.Context
import android.os.Build
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.edit
import org.koin.core.annotation.Single

/**
 * [ThemeProvider] on Android's per-app night mode, which also covers the launch screen. Before Android 12
 * AppCompat applies the theme to the activities.
 *
 * The choice is kept in shared preferences, as Android has no way to read its own copy and the first
 * screen can't wait for DataStore.
 */
@Single(createdAtStart = false, binds = [ThemeProvider::class])
class AppCompatThemeProvider(private val context: Context) : ThemeProvider {

    private val preferences = context.getSharedPreferences("theme", Context.MODE_PRIVATE)

    override fun selected(): AppTheme? = preferences.getString(THEME, null)?.let(AppTheme::of)

    override fun select(theme: AppTheme?) {
        preferences.edit { if (theme == null) remove(THEME) else putString(THEME, theme.code) }
        apply(theme)
    }

    override fun restore() = apply(selected())

    private fun apply(theme: AppTheme?) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            context.getSystemService(UiModeManager::class.java).setApplicationNightMode(
                when (theme) {
                    null -> UiModeManager.MODE_NIGHT_AUTO
                    AppTheme.LIGHT -> UiModeManager.MODE_NIGHT_NO
                    AppTheme.DARK -> UiModeManager.MODE_NIGHT_YES
                }
            )
        } else {
            AppCompatDelegate.setDefaultNightMode(
                when (theme) {
                    null -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
                    AppTheme.LIGHT -> AppCompatDelegate.MODE_NIGHT_NO
                    AppTheme.DARK -> AppCompatDelegate.MODE_NIGHT_YES
                }
            )
        }
    }

    private companion object {
        const val THEME = "theme"
    }
}
