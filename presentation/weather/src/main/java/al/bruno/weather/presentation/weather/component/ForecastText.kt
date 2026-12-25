package al.bruno.weather.presentation.weather.component

import al.bruno.weather.presentation.model.ConditionUiModel
import al.bruno.weather.presentation.model.ForecastUiModel
import al.bruno.weather.presentation.model.MainUiModel
import al.bruno.weather.presentation.model.WeatherUiModel
import al.bruno.weather.presentation.model.WindUiModel
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

private val DayTime = DateTimeFormatter.ofPattern("EEE d MMM HH:mm", Locale.ENGLISH)

/** The weather as text for the assistant, in the local time of the city. It has no coordinates. */
internal fun forecastText(weather: WeatherUiModel, forecast: ForecastUiModel): String = buildString {
    fun LocalDateTime.local() = plusSeconds(forecast.city.timezone.toLong()).format(DayTime)
    appendLine("City: ${weather.name}, ${forecast.city.country}")
    appendLine("Sunrise ${forecast.city.sunrise.local()}, sunset ${forecast.city.sunset.local()}")
    appendLine("Now, ${weather.dt.local()}: ${conditions(weather.condition, weather.main, weather.wind, weather.visibility)}")
    forecast.weather.forEach {
        appendLine("${it.dt.local()}: ${conditions(it.condition, it.main, it.wind, it.visibility)}, rain or snow ${(it.pop * 100).roundToInt()}%")
    }
}.trim()

private fun conditions(condition: ConditionUiModel, main: MainUiModel, wind: WindUiModel, visibility: Int?): String = listOfNotNull(
    condition.sky.name.lowercase().replace('_', ' '),
    "${main.temp.roundToInt()}°C",
    "feels like ${main.feelsLike.roundToInt()}°C",
    "wind ${wind.speed.roundToInt()} m/s",
    wind.gust?.let { "gusts ${it.roundToInt()} m/s" },
    visibility?.let { "visibility ${it.metersToKm(Locale.ENGLISH)} km" },
).joinToString()
