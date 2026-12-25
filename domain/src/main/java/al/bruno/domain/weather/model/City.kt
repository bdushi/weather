package al.bruno.domain.weather.model

import java.time.LocalDateTime

data class City(
    val name: String,
    val coordinates: Coordinates,
    val country: String,
    val timezone: Int,
    val sunrise: LocalDateTime,
    val sunset: LocalDateTime
)
