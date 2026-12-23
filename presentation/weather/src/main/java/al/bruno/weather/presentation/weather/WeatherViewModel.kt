package al.bruno.weather.presentation.weather

import al.bruno.domain.weather.model.CacheSearch
import al.bruno.domain.weather.model.Result
import al.bruno.domain.weather.location.LocationProvider
import al.bruno.domain.weather.usecase.DeleteCacheSearchUseCase
import al.bruno.domain.weather.usecase.GetCacheSearchUseCase
import al.bruno.domain.weather.usecase.GetDefaultCityUseCase
import al.bruno.domain.weather.usecase.GetForecastUseCase
import al.bruno.domain.weather.usecase.GetWeatherUseCase
import al.bruno.domain.weather.usecase.GetLargeTemperatureUseCase
import al.bruno.domain.weather.usecase.InsertCacheSearchUseCase
import al.bruno.domain.weather.usecase.ObserveDefaultCityUseCase
import al.bruno.domain.weather.usecase.SetLargeTemperatureUseCase
import al.bruno.weather.core.analytics.Analytics
import al.bruno.weather.core.analytics.invoke
import al.bruno.weather.core.viewmodel.MviViewModel
import al.bruno.weather.presentation.model.mapper.toCacheSearchUiModelList
import al.bruno.weather.presentation.model.mapper.toForecastUiModel
import al.bruno.weather.presentation.model.mapper.toWeatherUiModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch
import org.koin.core.annotation.KoinViewModel

/**
 * Executor for the weather screen. Every decision lives in [WeatherReducer]; this class only turns
 * [WeatherCommand]s into use-case calls and their results into [WeatherUIEvent]s.
 */
@KoinViewModel
class WeatherViewModel(
    private val getWeatherUseCase: GetWeatherUseCase,
    private val getForecastUseCase: GetForecastUseCase,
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

    override fun execute(command: WeatherCommand) {
        when (command) {
            is WeatherCommand.Track -> analytics(command.event)

            WeatherCommand.ObserveHistory -> launchUnique(WeatherCommand.ObserveHistory) {
                getCacheSearchUseCase()
                    .catch { e -> sendEvent(WeatherUIEvent.HistoryFailed(e.message)) }
                    .collect { sendEvent(WeatherUIEvent.HistoryChanged(it.toCacheSearchUiModelList())) }
            }

            WeatherCommand.ObserveSettings -> launchUnique(WeatherCommand.ObserveSettings) {
                getLargeTemperatureUseCase()
                    .catch { /* Unreadable settings: keep the default */ }
                    .collect { sendEvent(WeatherUIEvent.TemperatureStyleChanged(it)) }
            }

            WeatherCommand.ObserveDefaultCity -> launchUnique(WeatherCommand.ObserveDefaultCity) {
                observeDefaultCityUseCase()
                    .drop(1) // The first is the current value, not a change
                    .catch { /* Unreadable settings: keep the current city */ }
                    .collect { sendEvent(WeatherUIEvent.DefaultCityChanged) }
            }

            is WeatherCommand.SaveTemperatureStyle -> viewModelScope.launch {
                try {
                    setLargeTemperatureUseCase(command.large)
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Exception) {
                    // Not critical: the choice still applies until the app closes.
                }
            }

            is WeatherCommand.ResolveStart -> launchUnique(RESOLVE_START) {
                sendEvent(resolveStart(command.requestId))
            }

            is WeatherCommand.FetchWeather -> fetchWeather(command)

            is WeatherCommand.SaveQuery -> viewModelScope.launch {
                try {
                    insertCacheSearchUseCase(CacheSearch(id = 0, query = command.query))
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Exception) {
                    // Not critical for the user: the search itself succeeded.
                }
            }

            is WeatherCommand.DeleteQuery -> viewModelScope.launch {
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
        val city = try {
            getDefaultCityUseCase()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            null // Unreadable settings: use the location
        }
        if (city != null) return WeatherUIEvent.DefaultCityResolved(requestId, city)
        val coord = locationProvider.currentLocation() ?: return WeatherUIEvent.LocationUnavailable(requestId)
        return WeatherUIEvent.LocationResolved(requestId, lat = coord.lat, lon = coord.lon)
    }

    private fun fetchWeather(command: WeatherCommand.FetchWeather) = launchUnique(FETCH_WEATHER) {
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
        is WeatherTarget.Coordinates -> mapOf("lat" to lat.toString(), "lon" to lon.toString())
    }

    private companion object {
        const val FETCH_WEATHER = "fetchWeather"
        const val RESOLVE_START = "resolveStart"
    }
}
