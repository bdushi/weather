package al.bruno.weather.data.di

import al.bruno.weather.data.BuildConfig
import al.bruno.weather.data.serialization.LocalDateTimeSerialization
import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import io.ktor.client.engine.cio.endpoint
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

@Module
@ComponentScan
@Configuration
class NetworkModule {
    @Single(createdAtStart = false)
    fun networkModule(): HttpClient =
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
                    host = "api.openweathermap.org"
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
        }
}