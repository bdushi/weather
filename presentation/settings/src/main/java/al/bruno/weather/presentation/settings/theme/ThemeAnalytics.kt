package al.bruno.weather.presentation.settings.theme

import al.bruno.domain.weather.theme.AppTheme
import al.bruno.weather.core.analytics.Event
import al.bruno.weather.core.analytics.EventConfiguration

/** @property theme null follows the phone's theme */
internal data class ThemeChanged(val theme: AppTheme?) : Event {
    override val name = "theme_changed"
    override val configuration: EventConfiguration = { set("theme", theme?.code ?: "phone") }
}
