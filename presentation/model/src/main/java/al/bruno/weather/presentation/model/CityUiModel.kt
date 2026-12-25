package al.bruno.weather.presentation.model

import java.time.LocalDateTime

data class CityUiModel(
    val name: String,
    val coordinates: CoordinatesUiModel,
    val country: String,
    val timezone: Int,
    val sunrise: LocalDateTime,
    val sunset: LocalDateTime
)
