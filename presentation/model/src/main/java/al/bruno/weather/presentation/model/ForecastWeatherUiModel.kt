package al.bruno.weather.presentation.model

import java.time.LocalDateTime

data class ForecastWeatherUiModel(
    val dt: LocalDateTime,
    val main: MainUiModel,
    val condition: ConditionUiModel,
    val wind: WindUiModel,
    val visibility: Int?,
    val pop: Double
)
