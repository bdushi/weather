package al.bruno.domain.weather.model

import java.time.LocalDateTime

data class ForecastWeather(
    val dt: LocalDateTime,
    val main: Main,
    val condition: Condition,
    val wind: Wind,
    val visibility: Int?,
    val pop: Double
)
