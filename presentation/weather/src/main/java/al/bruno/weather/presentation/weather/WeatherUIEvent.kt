package al.bruno.weather.presentation.weather

import al.bruno.domain.weather.model.WeatherModel
import al.bruno.weather.core.viewmodel.UIEvent
import al.bruno.weather.presentation.model.CacheSearchUiModel
import al.bruno.weather.presentation.model.CitySuggestionUiModel
import al.bruno.weather.presentation.model.CoordinatesUiModel
import al.bruno.weather.presentation.model.ForecastUiModel
import al.bruno.weather.presentation.model.WeatherUiModel

/**
 * What can happen on the weather screen.
 *
 * - [OnSearchTextChanged]: The text in the search field changed.
 * - [OnSearchDismissed]: The search was closed without searching.
 * - [OnResumed]: The screen is in front, also after coming back to it.
 * - [OnToggleTemperatureStyle]: Switch between the large and the compact temperature.
 * - [OnLanguageShown]: The screen is shown in [language], a language tag: at first, and after every change.
 * - [DefaultCityChanged]: Another default city was chosen in the settings.
 * - [WeatherModelChanged]: The chosen weather model: at first, and after every change.
 * - [SuggestionsLoaded]: Empty also when they could not be loaded.
 */
sealed interface WeatherUIEvent : UIEvent {

    // ---- Intents: sent by the UI (Started is sent by the ViewModel's init) ----

    data object Started : WeatherUIEvent
    data class Search(val query: String) : WeatherUIEvent
    data class OnSearchTextChanged(val text: String) : WeatherUIEvent
    data class OnSuggestionSelected(val suggestion: CitySuggestionUiModel) : WeatherUIEvent
    data object OnSearchDismissed : WeatherUIEvent
    data class OnSelectedItems(val item: CacheSearchUiModel) : WeatherUIEvent
    data object OnResumed : WeatherUIEvent
    data object OnRetry : WeatherUIEvent
    data object OnToggleTemperatureStyle : WeatherUIEvent
    data class OnLanguageShown(val language: String) : WeatherUIEvent
    data class OnDeleteCacheSearch(val item: CacheSearchUiModel) : WeatherUIEvent

    // ---- Results: sent only by the executor (WeatherViewModel), never by the UI ----

    data class LocationResolved(val requestId: Long, val lat: Double, val lon: Double) : WeatherUIEvent
    data class DefaultCityResolved(
        val requestId: Long,
        val city: String,
        val coordinates: CoordinatesUiModel? = null,
    ) : WeatherUIEvent
    data object DefaultCityChanged : WeatherUIEvent
    data class WeatherModelChanged(val model: WeatherModel) : WeatherUIEvent
    data class LocationUnavailable(val requestId: Long) : WeatherUIEvent
    data class WeatherLoaded(
        val requestId: Long,
        val cityName: String,
        val weather: WeatherUiModel,
        val forecast: ForecastUiModel,
    ) : WeatherUIEvent
    data class WeatherFailed(val requestId: Long, val message: String?, val isNotFound: Boolean = false) : WeatherUIEvent
    data class TemperatureStyleChanged(val large: Boolean) : WeatherUIEvent
    data class SuggestionsLoaded(val text: String, val suggestions: List<CitySuggestionUiModel>) : WeatherUIEvent
    data class HistoryChanged(val items: List<CacheSearchUiModel>) : WeatherUIEvent
    data class HistoryFailed(val message: String?) : WeatherUIEvent
    data class DeleteFailed(val item: CacheSearchUiModel, val message: String?) : WeatherUIEvent
}
