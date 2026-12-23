package al.bruno.weather.presentation.weather.preview

import al.bruno.weather.presentation.model.LoadState
import al.bruno.weather.presentation.weather.WeatherUIScreen
import al.bruno.weather.presentation.weather.WeatherUIState
import androidx.compose.ui.tooling.preview.PreviewParameterProvider

/** Every state of [WeatherUIScreen] shown in its preview. Add new states here. */
internal class WeatherUIStatePreviewProvider : PreviewParameterProvider<WeatherUIState> {
    private val states = listOf(
        "Success" to WeatherUIState(
            query = "Tirana",
            weatherUiModel = PreviewData.weather,
            forecastUiModel = PreviewData.forecast,
            loadState = LoadState.Success,
            cacheSearch = PreviewData.searches,
        ),
        "Success compact" to WeatherUIState(
            query = "Tirana",
            weatherUiModel = PreviewData.weather,
            forecastUiModel = PreviewData.forecast,
            loadState = LoadState.Success,
            largeTemperature = false,
        ),
        "First load" to WeatherUIState(loadState = LoadState.Loading),
        "Loading next city" to WeatherUIState(
            query = "Rome",
            weatherUiModel = PreviewData.weather,
            forecastUiModel = PreviewData.forecast,
            loadState = LoadState.Loading,
        ),
        "No location" to WeatherUIState(loadState = LoadState.NoLocation),
        "City not found" to WeatherUIState(query = "Osloo", loadState = LoadState.Error(message = null, isNotFound = true)),
        "Error" to WeatherUIState(loadState = LoadState.Error("No internet connection")),
    )

    override val values: Sequence<WeatherUIState> = states.asSequence().map { it.second }

    override fun getDisplayName(index: Int): String? = states.getOrNull(index)?.first
}
