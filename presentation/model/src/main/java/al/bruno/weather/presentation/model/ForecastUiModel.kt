package al.bruno.weather.presentation.model

data class ForecastUiModel(
    val weather: List<ForecastWeatherUiModel>,
    val city: CityUiModel
)