package al.bruno.weather.presentation.weather

import al.bruno.weather.core.viewmodel.UIEvent
import al.bruno.weather.presentation.model.CacheSearchUiModel
import al.bruno.weather.presentation.model.ForecastUiModel
import al.bruno.weather.presentation.model.WeatherUiModel

sealed interface WeatherUIEvent : UIEvent {

    // ---- Intents: sent by the UI (Started is sent by the ViewModel's init) ----

    data object Started : WeatherUIEvent
    data class Search(val query: String) : WeatherUIEvent
    /** The search was closed without searching. */
    data object OnSearchDismissed : WeatherUIEvent
    data class OnSelectedItems(val query: String) : WeatherUIEvent
    /** The screen is in front, also after coming back to it. */
    data object OnResumed : WeatherUIEvent
    data object OnRetry : WeatherUIEvent
    /** Switch between the large and the compact temperature. */
    data object OnToggleTemperatureStyle : WeatherUIEvent
    /** The screen is shown in [language], a language tag: at first, and after every change. */
    data class OnLanguageShown(val language: String) : WeatherUIEvent
    data class OnDeleteCacheSearch(val item: CacheSearchUiModel) : WeatherUIEvent

    // ---- Results: sent only by the executor (WeatherViewModel), never by the UI ----

    data class LocationResolved(val requestId: Long, val lat: Double, val lon: Double) : WeatherUIEvent
    data class DefaultCityResolved(val requestId: Long, val city: String) : WeatherUIEvent
    /** Another default city was chosen in the settings. */
    data object DefaultCityChanged : WeatherUIEvent
    data class LocationUnavailable(val requestId: Long) : WeatherUIEvent
    data class WeatherLoaded(
        val requestId: Long,
        val cityName: String,
        val weather: WeatherUiModel,
        val forecast: ForecastUiModel,
    ) : WeatherUIEvent
    data class WeatherFailed(val requestId: Long, val message: String?, val isNotFound: Boolean = false) : WeatherUIEvent
    data class TemperatureStyleChanged(val large: Boolean) : WeatherUIEvent
    data class HistoryChanged(val items: List<CacheSearchUiModel>) : WeatherUIEvent
    data class HistoryFailed(val message: String?) : WeatherUIEvent
    data class DeleteFailed(val item: CacheSearchUiModel, val message: String?) : WeatherUIEvent
}
