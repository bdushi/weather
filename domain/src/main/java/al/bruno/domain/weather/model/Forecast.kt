package al.bruno.domain.weather.model

data class Forecast(
    val weather: List<ForecastWeather>,
    val city: City
)
