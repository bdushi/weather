package al.bruno.weather.presentation.weather.component

import al.bruno.weather.presentation.model.ConditionUiModel
import al.bruno.weather.presentation.model.ForecastUiModel
import al.bruno.weather.presentation.model.MainUiModel
import al.bruno.weather.presentation.model.WeatherUiModel
import al.bruno.weather.presentation.model.WindUiModel
import java.util.Locale

/**
 * The weather at one point in time: now, or one step of the forecast.
 *
 * @property time Local day and time, or null for now.
 */
internal data class WeatherMoment(
    val time: String?,
    val condition: ConditionUiModel,
    val main: MainUiModel,
    val wind: WindUiModel,
    val visibility: Int?,
) {
    val isNow get() = time == null
}

internal fun WeatherUiModel.toMoment() =
    WeatherMoment(time = null, condition = weather.first(), main = main, wind = wind, visibility = visibility)

/** Now, followed by every forecast step. */
internal fun moments(weather: WeatherUiModel, forecast: ForecastUiModel, locale: Locale): List<WeatherMoment> =
    listOf(weather.toMoment()) + forecast.weather.map {
        WeatherMoment(
            time = it.dt.toCityDayTime(forecast.city.timezone, locale),
            condition = it.weather.first(),
            main = it.main,
            wind = it.wind,
            visibility = it.visibility,
        )
    }
