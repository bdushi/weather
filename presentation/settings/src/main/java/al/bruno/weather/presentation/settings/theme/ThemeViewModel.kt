package al.bruno.weather.presentation.settings.theme

import al.bruno.domain.weather.theme.AppTheme
import al.bruno.domain.weather.theme.ThemeProvider
import al.bruno.weather.core.analytics.Analytics
import al.bruno.weather.core.analytics.invoke
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.koin.core.annotation.KoinViewModel

/**
 * The theme chosen for the app.
 *
 * @property selected Null follows the phone's theme.
 */
@KoinViewModel
class ThemeViewModel(
    private val themeProvider: ThemeProvider,
    private val analytics: Analytics,
) : ViewModel() {

    private val _selected = MutableStateFlow(themeProvider.selected())

    val selected: StateFlow<AppTheme?> = _selected.asStateFlow()

    fun select(theme: AppTheme?) {
        if (theme == _selected.value) return
        _selected.value = theme
        analytics(ThemeChanged(theme))
        themeProvider.select(theme)
    }
}
