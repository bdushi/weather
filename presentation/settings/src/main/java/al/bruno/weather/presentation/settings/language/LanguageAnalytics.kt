package al.bruno.weather.presentation.settings.language

import al.bruno.domain.weather.language.AppLanguage
import al.bruno.weather.core.analytics.Event
import al.bruno.weather.core.analytics.EventConfiguration

/** @property language null follows the phone's language */
internal data class LanguageChanged(val language: AppLanguage?) : Event {
    override val name = "language_changed"
    override val configuration: EventConfiguration = { set("language", language?.code ?: "phone") }
}
