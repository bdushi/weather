package al.bruno.weather.data

import al.bruno.domain.weather.language.LanguageProvider
import al.bruno.weather.data.di.OpenWeather
import al.bruno.weather.data.network.PlaceNetworkDataSource
import al.bruno.weather.data.network.model.PlaceResponse
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import org.koin.core.annotation.Single

/** Uses OpenWeather, as Open-Meteo can't tell the name of the city at a place. */
@Single(createdAtStart = false, binds = [PlaceNetworkDataSource::class])
class PlaceDataSource(
    @OpenWeather private val httpClient: HttpClient,
    private val languageProvider: LanguageProvider,
) : PlaceNetworkDataSource {
    override suspend fun place(query: Map<String, String>): PlaceResponse {
        return httpClient.get("/data/2.5/weather") {
            query.forEach { (key, value) ->
                parameter(key, value)
            }
            parameter("appid", BuildConfig.API_KEY)
            parameter("lang", languageProvider.current().code)
        }.body()
    }
}
