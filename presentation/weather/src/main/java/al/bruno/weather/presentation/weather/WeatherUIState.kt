package al.bruno.weather.presentation.weather

import al.bruno.weather.core.viewmodel.UIState
import al.bruno.weather.presentation.model.CacheSearchUiModel
import al.bruno.weather.presentation.model.ForecastUiModel
import al.bruno.weather.presentation.model.LoadState
import al.bruno.weather.presentation.model.WeatherUiModel

data class WeatherUIState(
    /** The city shown or being loaded, not what is being typed in the search. Empty until it is known. */
    val query: String = "",
    val weatherUiModel: WeatherUiModel? = null,
    val forecastUiModel: ForecastUiModel? = null,
    val loadState: LoadState = LoadState.Loading,
    val cacheSearch: List<CacheSearchUiModel> = emptyList(),
    /** True for the very large temperature, false for the compact one. */
    val largeTemperature: Boolean = true,
    // Reducer bookkeeping, not rendered
    /** Id of the latest fetch; results for any other id are stale and ignored. */
    val requestId: Long = 0,
    /** Query to save to history once the current fetch succeeds. */
    val pendingSave: String? = null,
    /** What the latest fetch asked for, or null while the start is still being resolved. */
    val target: WeatherTarget? = null,
    /** What the weather on screen was fetched for, to go back to it after a search that found nothing. */
    val shownTarget: WeatherTarget? = null,
    /** Language tag the weather was fetched in. */
    val language: String? = null,
) : UIState
