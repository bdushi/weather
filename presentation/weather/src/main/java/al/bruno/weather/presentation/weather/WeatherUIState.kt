package al.bruno.weather.presentation.weather

import al.bruno.domain.weather.model.WeatherModel
import al.bruno.weather.core.viewmodel.UIState
import al.bruno.weather.presentation.model.CacheSearchUiModel
import al.bruno.weather.presentation.model.CitySuggestionUiModel
import al.bruno.weather.presentation.model.ForecastUiModel
import al.bruno.weather.presentation.model.LoadState
import al.bruno.weather.presentation.model.WeatherUiModel

/**
 * Everything the weather screen shows, and what [WeatherReducer] has to remember.
 *
 * @property query The city shown or being loaded, not what is being typed in the search. Empty until it is known.
 * @property suggestions Cities that match what is being typed in the search.
 * @property isLoadingSuggestions True while [suggestions] are still those of an earlier text.
 * @property largeTemperature True for the very large temperature, false for the compact one.
 * @property searchText What is being typed in the search; suggestions for any other text are stale and ignored.
 * @property requestId Id of the latest fetch; results for any other id are stale and ignored.
 * @property pendingSave Query to save to history once the current fetch succeeds.
 * @property target What the latest fetch asked for, or null while the start is still being resolved.
 * @property shownTarget What the weather on screen was fetched for, to go back to it after a search that found nothing.
 * @property language Language tag the weather was fetched in.
 * @property weatherModel Where the weather comes from, or null until it is known.
 * @property shownSearches All earlier searches, or only the matching ones while there are [suggestions], or they are loading.
 * @property shownSuggestions The [suggestions] that are not already shown as an earlier search.
 */
data class WeatherUIState(
    val query: String = "",
    val weatherUiModel: WeatherUiModel? = null,
    val forecastUiModel: ForecastUiModel? = null,
    val loadState: LoadState = LoadState.Loading,
    val cacheSearch: List<CacheSearchUiModel> = emptyList(),
    val suggestions: List<CitySuggestionUiModel> = emptyList(),
    val isLoadingSuggestions: Boolean = false,
    val largeTemperature: Boolean = true,
    // Reducer bookkeeping, not rendered
    val searchText: String = "",
    val requestId: Long = 0,
    val pendingSave: String? = null,
    val target: WeatherTarget? = null,
    val shownTarget: WeatherTarget? = null,
    val language: String? = null,
    val weatherModel: WeatherModel? = null,
) : UIState {

    val shownSearches: List<CacheSearchUiModel>
        get() = if (suggestions.isEmpty() && !isLoadingSuggestions) cacheSearch
        else cacheSearch.filter { it.query.startsWith(searchText, ignoreCase = true) }

    val shownSuggestions: List<CitySuggestionUiModel>
        get() = suggestions.filterNot { city -> shownSearches.any { it.query == city.name && it.region == city.region } }
}
