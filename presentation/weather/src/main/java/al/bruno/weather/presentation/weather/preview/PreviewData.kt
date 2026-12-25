package al.bruno.weather.presentation.weather.preview

import al.bruno.domain.weather.model.Sky
import al.bruno.weather.presentation.model.CacheSearchUiModel
import al.bruno.weather.presentation.model.CitySuggestionUiModel
import al.bruno.weather.presentation.model.CityUiModel
import al.bruno.weather.presentation.model.ConditionUiModel
import al.bruno.weather.presentation.model.CoordinatesUiModel
import al.bruno.weather.presentation.model.ForecastUiModel
import al.bruno.weather.presentation.model.ForecastWeatherUiModel
import al.bruno.weather.presentation.model.MainUiModel
import al.bruno.weather.presentation.model.SysUiModel
import al.bruno.weather.presentation.model.WeatherUiModel
import al.bruno.weather.presentation.model.WindUiModel
import java.time.LocalDateTime

/**
 * Fixed sample models for `@Preview` functions. Not used by the running app.
 *
 * @property coldWeather Longest temperature text, and no visibility.
 */
internal object PreviewData {
    private val time: LocalDateTime = LocalDateTime.of(2026, 1, 15, 12, 0)
    private val coordinates = CoordinatesUiModel(lon = 19.82, lat = 41.33)
    private val rain = ConditionUiModel(Sky.RAIN, isDay = true)

    private val snow = ConditionUiModel(Sky.SNOW, isDay = true)

    val searches = listOf(
        CacheSearchUiModel(id = 1, query = "Tirana"),
        CacheSearchUiModel(id = 2, query = "Rome"),
    )

    val suggestions = listOf(
        CitySuggestionUiModel(name = "Tirana", region = "Albania", coordinates = coordinates),
        CitySuggestionUiModel(name = "Tiraspol", region = "Moldova", coordinates = coordinates),
    )

    val weather = WeatherUiModel(
        coordinates = coordinates,
        condition = rain,
        main = main(temp = 9.0),
        visibility = 10_000,
        wind = WindUiModel(speed = 3.5, deg = 180),
        dt = time,
        sys = SysUiModel(
            country = "AL",
            sunrise = time.withHour(6).withMinute(5),
            sunset = time.withHour(15).withMinute(42),
        ),
        timezone = 3600,
        id = 1,
        name = "Tirana",
    )

    val coldWeather = weather.copy(main = main(temp = -12.0), visibility = null)

    val forecast = ForecastUiModel(
        weather = List(6) { index ->
            val dt = time.plusHours(index * 3L)
            ForecastWeatherUiModel(
                dt = dt,
                main = main(temp = 8.0 + index),
                condition = if (index % 2 == 0) rain else snow,
                        wind = WindUiModel(speed = 3.5, deg = 180),
                visibility = 10_000,
                pop = 0.4,
            )
        },
        city = CityUiModel(
            name = "Tirana",
            coordinates = coordinates,
            country = "AL",
            timezone = 3600,
            sunrise = time.withHour(7),
            sunset = time.withHour(17),
        ),
    )

    private fun main(temp: Double) = MainUiModel(
        temp = temp,
        feelsLike = temp - 1,
        tempMin = temp - 3,
        tempMax = temp + 2,
        pressure = 1015,
        humidity = 80,
    )
}
