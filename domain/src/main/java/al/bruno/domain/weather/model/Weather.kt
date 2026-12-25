package al.bruno.domain.weather.model

import java.time.LocalDateTime

data class Weather(
    val coordinates: Coordinates,
    val condition: Condition,
    val main: Main,
    val visibility: Int?,
    val wind: Wind,
    val dt: LocalDateTime,
    val sys: Sys,
    val timezone: Int,
    val id: Long,
    val name: String
)