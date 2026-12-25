package al.bruno.weather.data.repository

import al.bruno.domain.weather.model.CityWeather
import al.bruno.domain.weather.model.Result
import al.bruno.domain.weather.repository.SettingsRepository
import al.bruno.domain.weather.repository.WeatherRepository
import al.bruno.weather.data.network.WeatherNetworkDataSource
import al.bruno.weather.data.repository.mapper.toCityWeather
import io.ktor.client.plugins.ResponseException
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first
import org.koin.core.annotation.Single

/**
 * When the chosen model can't be loaded this is an error: another model could say something else, without the user
 * knowing.
 *
 * - [result]: Without a network, after a timeout or with malformed JSON it is still a [Result], never a crash.
 */
@Single(createdAtStart = false, binds = [WeatherRepository::class])
class WeatherRepositoryImpl(
    private val weatherNetworkDataSource: WeatherNetworkDataSource,
    private val settingsRepository: SettingsRepository,
) : WeatherRepository {
    override suspend fun weather(query: Map<String, String>): Result<CityWeather> = result {
        weatherNetworkDataSource.weather(query, settingsRepository.weatherModel.first()).toCityWeather()
    }

    override suspend fun cityName(query: Map<String, String>): Result<String> = result {
        weatherNetworkDataSource.city(query).city.name
    }

    private suspend fun <T> result(load: suspend () -> T): Result<T> = try {
        Result.Success(load())
    } catch (ex: ResponseException) {
        Result.Error(ex.response.status.description, isNotFound = ex.response.status == HttpStatusCode.NotFound)
    } catch (ex: CancellationException) {
        throw ex
    } catch (ex: Exception) {
        Result.Error(ex.message)
    }
}
