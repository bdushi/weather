package al.bruno.weather.data.repository.mapper

import al.bruno.domain.weather.model.City
import al.bruno.domain.weather.model.CitySuggestion
import al.bruno.domain.weather.model.CityWeather
import al.bruno.domain.weather.model.Clouds
import al.bruno.domain.weather.model.Coordinates
import al.bruno.domain.weather.model.Forecast
import al.bruno.domain.weather.model.ForecastWeather
import al.bruno.domain.weather.model.Main
import al.bruno.domain.weather.model.Sys
import al.bruno.domain.weather.model.Weather
import al.bruno.domain.weather.model.Wind
import al.bruno.weather.data.network.model.CitySuggestionResponse
import al.bruno.weather.data.network.model.CoordinatesResponse
import al.bruno.weather.data.network.model.DaysResponse
import al.bruno.weather.data.network.model.HourResponse
import al.bruno.weather.data.network.model.PlaceResponse
import al.bruno.weather.data.network.model.WeatherResponse
import kotlin.math.roundToInt

fun CoordinatesResponse.toCoordinates() = Coordinates(
    lon = lon,
    lat = lat
)

/** The steps are the coming hours that can be divided by three, in the local time of the city, for five days. */
fun WeatherResponse.toCityWeather(place: PlaceResponse): CityWeather {
    val today = daily.dayOf(current)
    val sunrise = daily.sunrise[today]
    val sunset = daily.sunset[today]
    return CityWeather(
        weather = Weather(
            id = place.id,
            name = place.name,
            coordinates = place.coordinates.toCoordinates(),
            weather = listOf(current.toCondition()),
            main = current.toMain(daily),
            visibility = current.visibility?.roundToInt(),
            wind = current.toWind(),
            clouds = Clouds(all = current.cloudCover.roundToInt()),
            dt = current.time,
            sys = Sys(country = place.sys.country, sunrise = sunrise, sunset = sunset),
            timezone = utcOffsetSeconds
        ),
        forecast = Forecast(
            weather = hourly.toHours()
                .filter { it.time > current.time && it.time.plusSeconds(utcOffsetSeconds.toLong()).hour % STEP_HOURS == 0 }
                .take(MAX_STEPS)
                .map { it.toForecastWeather(daily) },
            city = City(
                name = place.name,
                coordinates = place.coordinates.toCoordinates(),
                country = place.sys.country,
                timezone = utcOffsetSeconds,
                sunrise = sunrise,
                sunset = sunset
            )
        )
    )
}

private const val STEP_HOURS = 3
private const val MAX_STEPS = 40

private fun DaysResponse.dayOf(hour: HourResponse): Int = time.indexOfLast { it <= hour.time }.coerceAtLeast(0)

private fun HourResponse.toCondition() = toCondition(weatherCode, isDay = isDay == 1)

private fun HourResponse.toMain(days: DaysResponse): Main {
    val day = days.dayOf(this)
    return Main(
        temp = temperature,
        feelsLike = feelsLike,
        tempMin = days.low[day] ?: temperature,
        tempMax = days.high[day] ?: temperature,
        pressure = pressure.roundToInt(),
        humidity = humidity.roundToInt()
    )
}

private fun HourResponse.toWind() = Wind(speed = windSpeed, deg = windDirection.roundToInt(), gust = gust)

private fun HourResponse.toForecastWeather(days: DaysResponse) = ForecastWeather(
    dt = time,
    main = toMain(days),
    weather = listOf(toCondition()),
    clouds = Clouds(all = cloudCover.roundToInt()),
    wind = toWind(),
    visibility = visibility?.roundToInt(),
    pop = (precipitationProbability ?: 0.0) / 100
)

/** Leaves out a region with the name of the city: "Albania", not "Tirana, Albania", for Tirana. */
fun CitySuggestionResponse.toCitySuggestion() = CitySuggestion(
    name = name,
    region = listOfNotNull(region.takeIf { it != name }, country).joinToString(),
    coordinates = Coordinates(lon = longitude, lat = latitude)
)
