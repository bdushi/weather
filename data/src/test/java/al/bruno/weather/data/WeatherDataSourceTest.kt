package al.bruno.weather.data

import al.bruno.domain.weather.model.WeatherModel
import al.bruno.weather.data.network.model.CoordinatesResponse
import al.bruno.weather.data.network.model.PlaceResponse
import al.bruno.weather.data.network.model.SysResponse
import al.bruno.weather.data.repository.mapper.toCityWeather
import al.bruno.weather.data.serialization.LocalDateTimeSerialization
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.http.HttpHeaders
import io.ktor.http.Url
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import java.time.LocalDateTime
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlinx.serialization.modules.SerializersModule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Two days in a city one hour ahead of UTC. It is 14:15 there, and the model ends at the 40th hour. */
class WeatherDataSourceTest {

    private val requests = mutableListOf<Url>()
    private val place = PlaceResponse(CoordinatesResponse(lon = 19.82, lat = 41.33), SysResponse("AL"), 1, "Tirana")
    private val midnight = 1_798_153_200L
    private val hours = 0 until 48

    private fun column(name: String, value: (Int) -> Any?) = "\"$name\":${hours.map(value)}"

    private val json = """{
        "utc_offset_seconds":3600,
        "current":{"time":${midnight + 14 * 3600 + 900},"temperature_2m":10.6,"apparent_temperature":9,"relative_humidity_2m":88,
            "pressure_msl":1015.4,"cloud_cover":100,"wind_speed_10m":1.7,"wind_direction_10m":131,"wind_gusts_10m":4.2,
            "weather_code":45,"is_day":1,"visibility":120.0,"precipitation_probability":3},
        "hourly":{
            ${column("time") { midnight + it * 3600 }},
            ${column("temperature_2m") { if (it < 40) it / 2.0 else null }},
            ${column("apparent_temperature") { 1.0 }}, ${column("relative_humidity_2m") { 80 }},
            ${column("pressure_msl") { 1010.0 }}, ${column("cloud_cover") { 20 }}, ${column("wind_speed_10m") { 2.0 }},
            ${column("wind_direction_10m") { 90 }}, ${column("wind_gusts_10m") { null }}, ${column("weather_code") { 1 }},
            ${column("is_day") { if (it % 24 in 7..15) 1 else 0 }}, ${column("visibility") { null }},
            ${column("precipitation_probability") { 40 }}},
        "daily":{"time":[$midnight,${midnight + 86_400}],"temperature_2m_max":[11.0,14.0],"temperature_2m_min":[2.0,3.0],
            "sunrise":[${midnight + 25_200},${midnight + 111_600}],"sunset":[${midnight + 58_000},${midnight + 144_400}]}
    }"""

    private suspend fun weather(model: WeatherModel) = WeatherDataSource(
        HttpClient(
            MockEngine { request ->
                requests += request.url
                respond(json, headers = headersOf(HttpHeaders.ContentType, "application/json"))
            }
        ) {
            install(ContentNegotiation) {
                json(Json {
                    ignoreUnknownKeys = true
                    serializersModule = SerializersModule { contextual(LocalDateTime::class, LocalDateTimeSerialization()) }
                })
            }
        }
    ).weather(place.coordinates, model)

    @Test
    fun `everything is asked from the one chosen model`() = runTest {
        weather(WeatherModel.GFS)
        val url = requests.single()
        assertEquals("gfs_seamless", url.parameters["models"])
        assertEquals(listOf("41.33", "19.82"), listOf(url.parameters["latitude"], url.parameters["longitude"]))
        assertEquals(url.parameters["current"], url.parameters["hourly"])
    }

    @Test
    fun `now has the sky, the visibility and the high and low of today`() = runTest {
        val now = weather(WeatherModel.ECMWF).toCityWeather(place).weather
        assertEquals("Fog" to "50d", now.weather.single().let { it.main to it.icon })
        assertEquals(120, now.visibility)
        assertEquals(listOf(10.6, 2.0, 11.0), with(now.main) { listOf(temp, tempMin, tempMax) })
        assertEquals("Tirana" to "AL", now.name to now.sys.country)
    }

    @Test
    fun `the steps are every third hour of the city, up to where the model ends`() = runTest {
        val steps = weather(WeatherModel.ICON).toCityWeather(place).forecast.weather
        assertEquals(listOf(15, 18, 21, 0, 3, 6, 9, 12, 15), steps.map { it.dt.plusHours(1).hour })
        assertEquals("02d" to "02n", steps[0].weather.single().icon to steps[1].weather.single().icon)
        assertEquals(listOf(11.0, 14.0), listOf(steps[2], steps[3]).map { it.main.tempMax })
        assertTrue(steps.all { it.visibility == null && it.pop == 0.4 })
    }
}
