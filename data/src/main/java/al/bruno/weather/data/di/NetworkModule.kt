package al.bruno.weather.data.di

import al.bruno.weather.data.BuildConfig
import al.bruno.weather.data.serialization.LocalDateTimeSerialization
import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig
import io.ktor.client.engine.cio.CIO
import io.ktor.client.engine.cio.CIOEngineConfig
import io.ktor.client.engine.cio.endpoint
import io.ktor.client.plugins.compression.ContentEncoding
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.ANDROID
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.http.URLProtocol
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import kotlinx.serialization.modules.SerializersModule
import org.koin.core.annotation.ComponentScan
import org.koin.core.annotation.Configuration
import org.koin.core.annotation.Module
import org.koin.core.annotation.Single
import java.time.LocalDateTime

/**
 * One client for each service, chosen with [OpenWeather], [OpenMeteo] or [OpenMeteoForecast].
 *
 * - [openWeatherClient]: Finds cities.
 * - [openMeteoClient]: City suggestions. Gives up soon, as they are only useful while typing.
 * - [openMeteoForecastClient]: Weather and forecast.
 * - [httpClient]: What the clients have in common.
 */
@Module
@ComponentScan
@Configuration
class NetworkModule {
    @Single(createdAtStart = false)
    @OpenWeather
    fun openWeatherClient(): HttpClient = httpClient(host = "api.openweathermap.org")

    @Single(createdAtStart = false)
    @OpenMeteo
    fun openMeteoClient(): HttpClient = httpClient(host = "geocoding-api.open-meteo.com") {
        install(ContentEncoding) { gzip() }
        giveUpSoon(timeoutMillis = 3_000)
    }

    @Single(createdAtStart = false)
    @OpenMeteoForecast
    fun openMeteoForecastClient(): HttpClient = httpClient(host = "api.open-meteo.com") {
        install(ContentEncoding) { gzip() }
        giveUpSoon(timeoutMillis = 8_000)
    }

    private fun httpClient(host: String, configure: HttpClientConfig<CIOEngineConfig>.() -> Unit = {}): HttpClient =
        HttpClient(CIO) {
            expectSuccess = true
            engine {
                requestTimeout = 30_000
                endpoint {
                    maxConnectionsPerRoute = 10
                }
            }
            defaultRequest {
                url {
                    protocol = URLProtocol.HTTPS
                    this.host = host
                }
            }
            install(Logging) {
                // Full logs include the API key, so never log in release builds
                level = if (BuildConfig.DEBUG) LogLevel.ALL else LogLevel.NONE
                logger = Logger.ANDROID
            }
            install(ContentNegotiation) {
                json(Json {
                    ignoreUnknownKeys = true // Ignore missing fields in the JSON
                    prettyPrint = true
                    isLenient = true
                    serializersModule = SerializersModule {
                        contextual(LocalDateTime::class, LocalDateTimeSerialization())
                    }
                })
            }
            configure()
        }
}
