package al.bruno.domain.weather.model

/** The weather now and the forecast of one city, from the same [WeatherModel]. */
data class CityWeather(val weather: Weather, val forecast: Forecast)
