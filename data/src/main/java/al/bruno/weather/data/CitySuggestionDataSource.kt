package al.bruno.weather.data

import al.bruno.domain.weather.language.LanguageProvider
import al.bruno.weather.data.di.OpenMeteo
import al.bruno.weather.data.network.CitySuggestionNetworkDataSource
import al.bruno.weather.data.network.model.CitySuggestionsResponse
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import org.koin.core.annotation.Single

/** Uses Open-Meteo, as the search of OpenWeather only finds complete names. */
@Single(createdAtStart = false, binds = [CitySuggestionNetworkDataSource::class])
class CitySuggestionDataSource(
    @OpenMeteo private val httpClient: HttpClient,
    private val languageProvider: LanguageProvider,
) : CitySuggestionNetworkDataSource {
    override suspend fun suggestions(text: String, count: Int): CitySuggestionsResponse {
        return httpClient.get("/v1/search") {
            parameter("name", text)
            parameter("count", count)
            parameter("language", languageProvider.current().code)
            parameter("format", "json")
        }.body()
    }
}
