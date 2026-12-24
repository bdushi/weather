package al.bruno.weather.presentation.weather

import al.bruno.domain.weather.model.CacheSearch
import al.bruno.domain.weather.model.Coordinates
import al.bruno.domain.weather.model.Result
import al.bruno.domain.weather.location.LocationProvider
import al.bruno.domain.weather.usecase.DeleteCacheSearchUseCase
import al.bruno.domain.weather.usecase.GetCacheSearchUseCase
import al.bruno.domain.weather.usecase.GetCitySuggestionsUseCase
import al.bruno.domain.weather.usecase.GetDefaultCityUseCase
import al.bruno.domain.weather.usecase.GetForecastUseCase
import al.bruno.domain.weather.usecase.GetWeatherUseCase
import al.bruno.domain.weather.usecase.GetLargeTemperatureUseCase
import al.bruno.domain.weather.usecase.InsertCacheSearchUseCase
import al.bruno.domain.weather.usecase.ObserveDefaultCityUseCase
import al.bruno.domain.weather.usecase.SetLargeTemperatureUseCase
import al.bruno.weather.core.analytics.Analytics
import al.bruno.weather.core.analytics.invoke
import al.bruno.weather.core.common.orElse
import al.bruno.weather.core.viewmodel.MviViewModel
import al.bruno.weather.presentation.model.mapper.toCacheSearchUiModelList
import al.bruno.weather.presentation.model.mapper.toCitySuggestionUiModel
import al.bruno.weather.presentation.model.mapper.toCoordinatesUiModel
import al.bruno.weather.presentation.model.mapper.toForecastUiModel
import al.bruno.weather.presentation.model.mapper.toWeatherUiModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.drop
import org.koin.core.annotation.KoinViewModel

/**
 * Executor for the weather screen. Every decision lives in [WeatherReducer]; this class only turns
 * [WeatherCommand]s into use-case calls and their results into [WeatherUIEvent]s.
 *
 * Suggestions wait for a pause in the typing, as the next letter cancels the previous command. If they can't be
 * loaded there are none, and the search works as usual.
 */
@KoinViewModel
class WeatherViewModel(
    private val getWeatherUseCase: GetWeatherUseCase,
    private val getForecastUseCase: GetForecastUseCase,
    private val getCitySuggestionsUseCase: GetCitySuggestionsUseCase,
    private val getCacheSearchUseCase: GetCacheSearchUseCase,
    private val insertCacheSearchUseCase: InsertCacheSearchUseCase,
    private val deleteCacheSearchUseCase: DeleteCacheSearchUseCase,
    private val getLargeTemperatureUseCase: GetLargeTemperatureUseCase,
    private val setLargeTemperatureUseCase: SetLargeTemperatureUseCase,
    private val getDefaultCityUseCase: GetDefaultCityUseCase,
    private val observeDefaultCityUseCase: ObserveDefaultCityUseCase,
    private val locationProvider: LocationProvider,
    private val analytics: Analytics,
) : MviViewModel<WeatherUIState, WeatherUIEvent, WeatherUIEffect, WeatherCommand>(
    initialState = WeatherUIState(),
    reducer = WeatherReducer,
    debugChecks = BuildConfig.DEBUG,
) {

    init {
        sendEvent(WeatherUIEvent.Started)
    }

    override suspend fun execute(command: WeatherCommand) {
        when (command) {
            is WeatherCommand.Track -> analytics(command.event)

            WeatherCommand.ObserveHistory -> {
                getCacheSearchUseCase()
                    .catch { e -> sendEvent(WeatherUIEvent.HistoryFailed(e.message)) }
                    .collect { sendEvent(WeatherUIEvent.HistoryChanged(it.toCacheSearchUiModelList())) }
            }

            WeatherCommand.ObserveSettings -> {
                getLargeTemperatureUseCase()
                    .catch { /* Unreadable settings: keep the default */ }
                    .collect { sendEvent(WeatherUIEvent.TemperatureStyleChanged(it)) }
            }

            WeatherCommand.ObserveDefaultCity -> {
                observeDefaultCityUseCase()
                    .drop(1) // The first is the current value, not a change
                    .catch { /* Unreadable settings: keep the current city */ }
                    .collect { sendEvent(WeatherUIEvent.DefaultCityChanged) }
            }

            is WeatherCommand.SaveTemperatureStyle -> {
                // Not critical if it fails: the choice still applies until the app closes.
                orElse(Unit) { setLargeTemperatureUseCase(command.large) }
            }

            is WeatherCommand.ResolveStart -> {
                sendEvent(resolveStart(command.requestId))
            }

            is WeatherCommand.FetchWeather -> fetchWeather(command)

            is WeatherCommand.FetchSuggestions -> {
                delay(SUGGESTION_DELAY_MS)
                val suggestions = orElse(emptyList()) { getCitySuggestionsUseCase(command.text) }
                sendEvent(WeatherUIEvent.SuggestionsLoaded(command.text, suggestions.map { it.toCitySuggestionUiModel() }))
            }

            is WeatherCommand.SaveQuery -> {
                // Not critical if it fails: the search itself succeeded.
                orElse(Unit) {
                    insertCacheSearchUseCase(
                        CacheSearch(
                            id = 0,
                            query = command.query,
                            region = command.place?.region.orEmpty(),
                            coordinates = command.place?.let { Coordinates(lon = it.lon, lat = it.lat) },
                        )
                    )
                }
            }

            is WeatherCommand.DeleteQuery -> {
                try {
                    deleteCacheSearchUseCase(CacheSearch(id = command.item.id, query = command.item.query))
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    sendEvent(WeatherUIEvent.DeleteFailed(command.item, e.message))
                }
            }
        }
    }

    private suspend fun resolveStart(requestId: Long): WeatherUIEvent {
        // Unreadable settings: use the location
        val city = orElse(null) { getDefaultCityUseCase() }
        if (city != null) return WeatherUIEvent.DefaultCityResolved(requestId, city.name, city.coordinates?.toCoordinatesUiModel())
        val coordinates = locationProvider.currentLocation() ?: return WeatherUIEvent.LocationUnavailable(requestId)
        return WeatherUIEvent.LocationResolved(requestId, lat = coordinates.lat, lon = coordinates.lon)
    }

    private suspend fun fetchWeather(command: WeatherCommand.FetchWeather) {
        val params = command.target.toParams()
        val event = try {
            val (weather, forecast) = coroutineScope {
                val weather = async { getWeatherUseCase(params) }
                val forecast = async { getForecastUseCase(params) }
                weather.await() to forecast.await()
            }
            if (weather is Result.Success && forecast is Result.Success) {
                WeatherUIEvent.WeatherLoaded(
                    requestId = command.requestId,
                    cityName = weather.data.name,
                    weather = weather.data.toWeatherUiModel(),
                    forecast = forecast.data.toForecastUiModel(),
                )
            } else {
                val error = weather as? Result.Error ?: forecast as? Result.Error
                WeatherUIEvent.WeatherFailed(command.requestId, error?.error, error?.isNotFound == true)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            WeatherUIEvent.WeatherFailed(command.requestId, e.message)
        }
        sendEvent(event)
    }

    private fun WeatherTarget.toParams(): Map<String, String> = when (this) {
        is WeatherTarget.City -> mapOf("q" to name)
        is WeatherTarget.Place -> mapOf("lat" to lat.toString(), "lon" to lon.toString())
        is WeatherTarget.Coordinates -> mapOf("lat" to lat.toString(), "lon" to lon.toString())
    }

    private companion object {
        const val SUGGESTION_DELAY_MS = 300L
    }
}
