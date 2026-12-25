package al.bruno.weather.data

import al.bruno.domain.weather.language.LanguageProvider
import al.bruno.domain.weather.model.WeatherModel
import al.bruno.weather.data.di.WeatherServer
import al.bruno.weather.data.network.WeatherNetworkDataSource
import al.bruno.weather.data.network.model.CityAnswer
import al.bruno.weather.data.network.model.PlaceRequest
import al.bruno.weather.data.network.model.WeatherResponse
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import java.math.BigDecimal
import java.math.RoundingMode
import org.koin.core.annotation.Single

/** Rounds a place to about a kilometer, so that the exact one never leaves the phone. */
@Single(createdAtStart = false, binds = [WeatherNetworkDataSource::class])
class WeatherDataSource(
    @WeatherServer private val httpClient: HttpClient,
    private val languageProvider: LanguageProvider,
) : WeatherNetworkDataSource {
    override suspend fun weather(query: Map<String, String>, model: WeatherModel): WeatherResponse =
        httpClient.post("/v1/weather") { setBody(query.toRequest(model)) }.body()

    override suspend fun city(query: Map<String, String>): CityAnswer =
        httpClient.post("/v1/city") { setBody(query.toRequest()) }.body()

    private fun Map<String, String>.toRequest(model: WeatherModel? = null) = PlaceRequest(
        language = languageProvider.current().code,
        city = get("q"),
        lat = get("lat")?.rounded(),
        lon = get("lon")?.rounded(),
        model = model?.code,
    )

    private fun String.rounded() = BigDecimal(this).setScale(2, RoundingMode.HALF_UP).toDouble()
}
