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
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import kotlinx.serialization.modules.SerializersModule
import org.koin.core.annotation.ComponentScan
import org.koin.core.annotation.Configuration
import org.koin.core.annotation.Module
import org.koin.core.annotation.Single
import java.time.LocalDateTime

/**
 * One client for each service, chosen with [WeatherServer] or [OpenMeteo].
 *
 * - [weatherServerClient]: Cities and their weather, from our own server.
 * - [openMeteoClient]: City suggestions. Gives up soon, as they are only useful while typing.
 * - [httpClient]: What the clients have in common. Release builds never log, as the logs have the places.
 */
@Module
@ComponentScan
@Configuration
class NetworkModule {
    @Single(createdAtStart = false)
    @WeatherServer
    fun weatherServerClient(): HttpClient = httpClient(url = BuildConfig.SERVER_URL) {
        giveUpSoon(timeoutMillis = 10_000)
    }

    @Single(createdAtStart = false)
    @OpenMeteo
    fun openMeteoClient(): HttpClient = httpClient(url = "https://geocoding-api.open-meteo.com") {
        giveUpSoon(timeoutMillis = 3_000)
    }

    private fun httpClient(url: String, configure: HttpClientConfig<CIOEngineConfig>.() -> Unit): HttpClient =
        HttpClient(CIO) {
            expectSuccess = true
            engine {
                requestTimeout = 30_000
                endpoint {
                    maxConnectionsPerRoute = 10
                }
            }
            defaultRequest {
                url(url)
                contentType(ContentType.Application.Json)
            }
            install(ContentEncoding) { gzip() }
            install(Logging) {
                level = if (BuildConfig.DEBUG) LogLevel.ALL else LogLevel.NONE
                logger = Logger.ANDROID
            }
            install(ContentNegotiation) {
                json(Json {
                    ignoreUnknownKeys = true
                    decodeEnumsCaseInsensitive = true
                    serializersModule = SerializersModule {
                        contextual(LocalDateTime::class, LocalDateTimeSerialization())
                    }
                })
            }
            configure()
        }
}
