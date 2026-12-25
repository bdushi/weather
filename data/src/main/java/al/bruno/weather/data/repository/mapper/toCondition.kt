package al.bruno.weather.data.repository.mapper

import al.bruno.domain.weather.model.Condition

private class Sky(val lastCode: Int, val description: String, val main: String, val icon: String)

private val Skies = listOf(
    Sky(0, "clear", "Clear", "01"),
    Sky(1, "mostly clear", "Clear", "02"),
    Sky(2, "partly cloudy", "Clouds", "03"),
    Sky(3, "overcast", "Clouds", "04"),
    Sky(48, "fog", "Fog", "50"),
    Sky(57, "drizzle", "Drizzle", "09"),
    Sky(67, "rain", "Rain", "10"),
    Sky(77, "snow", "Snow", "13"),
    Sky(82, "rain showers", "Rain", "09"),
    Sky(86, "snow showers", "Snow", "13"),
    Sky(99, "thunderstorm", "Thunderstorm", "11"),
)

/**
 * A WMO code as a condition with the name of OpenWeather's icon. The same as in `server/src/forecast.js`, so that the
 * assistant shows the same sky.
 */
internal fun toCondition(weatherCode: Int, isDay: Boolean): Condition {
    val sky = Skies.firstOrNull { weatherCode <= it.lastCode } ?: Skies.last()
    return Condition(id = weatherCode, main = sky.main, description = sky.description, icon = sky.icon + if (isDay) "d" else "n")
}
