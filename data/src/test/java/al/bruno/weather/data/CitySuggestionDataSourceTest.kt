package al.bruno.weather.data

import al.bruno.domain.weather.language.AppLanguage
import al.bruno.weather.data.network.model.CitySuggestionResponse
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.http.HttpHeaders
import io.ktor.http.Url
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Test

class CitySuggestionDataSourceTest {

    private val requests = mutableListOf<Url>()

    private fun dataSource(response: String) = CitySuggestionDataSource(
        httpClient = HttpClient(
            MockEngine { request ->
                requests += request.url
                respond(response, headers = headersOf(HttpHeaders.ContentType, "application/json"))
            }
        ) {
            install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) }
        },
        languageProvider = mockk { every { current() } returns AppLanguage.ITALIAN },
    )

    @Test
    fun `suggestions are requested in the app's language, without the weather service's key`() = runTest {
        dataSource("{}").suggestions("San Fr", count = 10)
        val url = requests.single()
        assertEquals("/v1/search", url.encodedPath)
        assertEquals("San Fr", url.parameters["name"])
        assertEquals("10", url.parameters["count"])
        assertEquals("it", url.parameters["language"])
        assertEquals(null, url.parameters["appid"])
    }

    @Test
    fun `suggestions are parsed, also without a region or country`() = runTest {
        val json = """{"results":[
            {"id":1,"name":"Roma","latitude":41.89,"longitude":12.51,"feature_code":"PPLC","admin1":"Lazio","country":"Italia"},
            {"id":2,"name":"Lo","latitude":1.5,"longitude":2.5}
        ],"generationtime_ms":0.5}"""
        assertEquals(
            listOf(
                CitySuggestionResponse("Roma", 41.89, 12.51, "PPLC", "Lazio", "Italia"),
                CitySuggestionResponse("Lo", 1.5, 2.5),
            ),
            dataSource(json).suggestions("Rom", count = 10).results,
        )
    }

    @Test
    fun `no match has no results`() = runTest {
        val response = dataSource("""{"generationtime_ms":0.5}""").suggestions("xyzxyz", count = 10)
        assertEquals(emptyList<CitySuggestionResponse>(), response.results)
    }
}
