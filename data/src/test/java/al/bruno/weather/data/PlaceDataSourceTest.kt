package al.bruno.weather.data

import al.bruno.domain.weather.language.AppLanguage
import al.bruno.weather.data.network.model.CoordinatesResponse
import al.bruno.weather.data.network.model.PlaceResponse
import al.bruno.weather.data.network.model.SysResponse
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

class PlaceDataSourceTest {

    private val requests = mutableListOf<Url>()

    private fun dataSource(response: String) = PlaceDataSource(
        httpClient = HttpClient(
            MockEngine { request ->
                requests += request.url
                respond(response, headers = headersOf(HttpHeaders.ContentType, "application/json"))
            }
        ) {
            install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) }
        },
        languageProvider = mockk { every { current() } returns AppLanguage.ALBANIAN },
    )

    @Test
    fun `a city is found by its name, in the app's language`() = runTest {
        val json = """{"coord":{"lon":19.89,"lat":40.01},"main":{"temp":301.2},"sys":{"country":"AL","sunrise":1},"id":783148,"name":"Piqeras","cod":200}"""
        assertEquals(
            PlaceResponse(CoordinatesResponse(lon = 19.89, lat = 40.01), SysResponse("AL"), 783148, "Piqeras"),
            dataSource(json).place(mapOf("q" to "piqeras")),
        )
        assertEquals("piqeras" to "sq", requests.single().parameters.let { it["q"] to it["lang"] })
    }

    @Test
    fun `a place without a country is parsed`() = runTest {
        val place = dataSource("""{"coord":{"lon":0,"lat":0},"sys":{"sunrise":1},"id":1,"name":""}""").place(mapOf("lat" to "0", "lon" to "0"))
        assertEquals("", place.sys.country)
    }
}
