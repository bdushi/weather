package al.bruno.weather.data

import al.bruno.domain.weather.language.AppLanguage
import al.bruno.domain.weather.model.Condition
import al.bruno.domain.weather.model.Sky
import al.bruno.domain.weather.model.WeatherModel
import al.bruno.weather.data.repository.mapper.toCityWeather
import al.bruno.weather.data.serialization.LocalDateTimeSerialization
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.toByteArray
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import io.mockk.every
import io.mockk.mockk
import java.time.LocalDateTime
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.modules.SerializersModule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WeatherDataSourceTest {

    private val requests = mutableListOf<Pair<String, String>>()
    private val city = """"city":{"id":783148,"name":"Piqeras","country":"AL","lat":40.01,"lon":19.89}"""

    private fun moment(sky: String, visibility: String) = """{"time":1798204500,"sky":"$sky","isDay":false,"temperature":10.6,
        "feelsLike":9,"high":11,"low":2.5,"humidity":88,"pressure":1015,"windSpeed":1.7,"windDirection":131,"gusts":null,
        "visibility":$visibility,"precipitation":40}"""

    private fun weather(sky: String = "mostly_clear") =
        """{$city,"utcOffset":3600,"sunrise":1798178400,"sunset":1798211200,"now":${moment(sky, "120.4")},"steps":[${moment("fog", "null")}]}"""

    private fun dataSource(response: String) = WeatherDataSource(
        httpClient = HttpClient(
            MockEngine { request ->
                requests += request.url.encodedPath to request.body.toByteArray().decodeToString()
                respond(response, headers = headersOf(HttpHeaders.ContentType, "application/json"))
            }
        ) {
            defaultRequest { contentType(ContentType.Application.Json) }
            install(ContentNegotiation) {
                json(Json {
                    ignoreUnknownKeys = true
                    decodeEnumsCaseInsensitive = true
                    serializersModule = SerializersModule { contextual(LocalDateTime::class, LocalDateTimeSerialization()) }
                })
            }
        },
        languageProvider = mockk { every { current() } returns AppLanguage.ALBANIAN },
    )

    @Test
    fun `a place is rounded before it is sent, with the chosen model`() = runTest {
        dataSource(weather()).weather(mapOf("lat" to "41.327953", "lon" to "-0.000012"), WeatherModel.MET_OFFICE)
        assertEquals("/v1/weather" to """{"language":"sq","lat":41.33,"lon":0.0,"model":"met_office"}""", requests.single())
    }

    @Test
    fun `a city is found by its name, in the app's language`() = runTest {
        assertEquals("Piqeras", dataSource("{$city}").city(mapOf("q" to "piqeras")).city.name)
        assertEquals("/v1/city" to """{"language":"sq","city":"piqeras"}""", requests.single())
    }

    @Test
    fun `the weather is read, also without the values a model doesn't have`() = runTest {
        val (now, forecast) = dataSource(weather()).weather(mapOf("q" to "piqeras"), WeatherModel.ICON).toCityWeather()
        assertEquals(Condition(Sky.MOSTLY_CLEAR, isDay = false), now.condition)
        assertEquals(listOf(10.6, 2.5, 11.0), with(now.main) { listOf(temp, tempMin, tempMax) })
        assertEquals(120, now.visibility)
        assertEquals(LocalDateTime.of(2026, 12, 25, 13, 15), now.dt)
        assertEquals("Piqeras" to "AL", now.name to now.sys.country)
        val step = forecast.weather.single()
        assertEquals(Triple(Sky.FOG, null, 0.4), Triple(step.condition.sky, step.visibility, step.pop))
    }

    @Test
    fun `every sky has the name the server sends`() = runTest {
        Sky.entries.forEach {
            val weather = dataSource(weather(it.name.lowercase())).weather(mapOf("q" to "piqeras"), WeatherModel.GFS)
            assertEquals(it, weather.now.sky)
        }
        val unknown = runCatching { dataSource(weather("frogs")).weather(mapOf("q" to "piqeras"), WeatherModel.GFS) }
        assertTrue(generateSequence(unknown.exceptionOrNull()) { it.cause }.any { it is SerializationException })
    }
}
