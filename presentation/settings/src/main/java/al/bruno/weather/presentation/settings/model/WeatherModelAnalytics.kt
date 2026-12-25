package al.bruno.weather.presentation.settings.model

import al.bruno.domain.weather.model.WeatherModel
import al.bruno.weather.core.analytics.Event
import al.bruno.weather.core.analytics.EventConfiguration

internal data class WeatherModelChanged(val model: WeatherModel) : Event {
    override val name = "weather_model_changed"
    override val configuration: EventConfiguration = { set("model", model.name.lowercase()) }
}
