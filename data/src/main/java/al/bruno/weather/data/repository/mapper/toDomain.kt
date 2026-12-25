package al.bruno.weather.data.repository.mapper

import al.bruno.domain.weather.model.City
import al.bruno.domain.weather.model.CitySuggestion
import al.bruno.domain.weather.model.CityWeather
import al.bruno.domain.weather.model.Condition
import al.bruno.domain.weather.model.Coordinates
import al.bruno.domain.weather.model.Forecast
import al.bruno.domain.weather.model.ForecastWeather
import al.bruno.domain.weather.model.Main
import al.bruno.domain.weather.model.Sys
import al.bruno.domain.weather.model.Weather
import al.bruno.domain.weather.model.Wind
import al.bruno.weather.data.network.model.CitySuggestionResponse
import al.bruno.weather.data.network.model.MomentResponse
import al.bruno.weather.data.network.model.WeatherResponse
import kotlin.math.roundToInt

fun WeatherResponse.toCityWeather(): CityWeather {
    val coordinates = Coordinates(lon = city.lon, lat = city.lat)
    return CityWeather(
        weather = Weather(
            id = city.id,
            name = city.name,
            coordinates = coordinates,
            condition = now.toCondition(),
            main = now.toMain(),
            visibility = now.visibility?.roundToInt(),
            wind = now.toWind(),
            dt = now.time,
            sys = Sys(country = city.country, sunrise = sunrise, sunset = sunset),
            timezone = utcOffset
        ),
        forecast = Forecast(
            weather = steps.map { it.toForecastWeather() },
            city = City(
                name = city.name,
                coordinates = coordinates,
                country = city.country,
                timezone = utcOffset,
                sunrise = sunrise,
                sunset = sunset
            )
        )
    )
}

private fun MomentResponse.toCondition() = Condition(sky = sky, isDay = isDay)

private fun MomentResponse.toMain() = Main(
    temp = temperature,
    feelsLike = feelsLike,
    tempMin = low,
    tempMax = high,
    pressure = pressure,
    humidity = humidity
)

private fun MomentResponse.toWind() = Wind(speed = windSpeed, deg = windDirection, gust = gusts)

private fun MomentResponse.toForecastWeather() = ForecastWeather(
    dt = time,
    main = toMain(),
    condition = toCondition(),
    wind = toWind(),
    visibility = visibility?.roundToInt(),
    pop = (precipitation ?: 0.0) / 100
)

/** Leaves out a region with the name of the city: "Albania", not "Tirana, Albania", for Tirana. */
fun CitySuggestionResponse.toCitySuggestion() = CitySuggestion(
    name = name,
    region = listOfNotNull(region.takeIf { it != name }, country).joinToString(),
    coordinates = Coordinates(lon = longitude, lat = latitude)
)
