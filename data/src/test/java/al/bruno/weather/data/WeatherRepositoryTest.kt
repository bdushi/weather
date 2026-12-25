package al.bruno.weather.data

import al.bruno.domain.weather.model.Result
import al.bruno.domain.weather.model.WeatherModel
import al.bruno.domain.weather.repository.SettingsRepository
import al.bruno.weather.data.network.WeatherNetworkDataSource
import al.bruno.weather.data.network.model.CityAnswer
import al.bruno.weather.data.network.model.CityResponse
import al.bruno.weather.data.repository.WeatherRepositoryImpl
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class WeatherRepositoryTest {

    private val query = mapOf("q" to "piqeras")
    private val piqeras = CityAnswer(CityResponse(id = 1, name = "Piqeras", country = "AL", lat = 40.01, lon = 19.89))
    private val weather = mockk<WeatherNetworkDataSource> { coEvery { city(query) } returns piqeras }
    private val settings = mockk<SettingsRepository> { every { weatherModel } returns flowOf(WeatherModel.GFS) }
    private val repository = WeatherRepositoryImpl(weather, settings)

    @Test
    fun `the chosen model is asked, and no other when it fails`() = runTest {
        coEvery { weather.weather(any(), any()) } throws RuntimeException("Network error")
        assertEquals(Result.Error("Network error"), repository.weather(query))
        coVerify(exactly = 1) { weather.weather(any(), any()) }
        coVerify { weather.weather(query, WeatherModel.GFS) }
    }

    @Test
    fun `the name of a city needs no weather`() = runTest {
        assertEquals(Result.Success("Piqeras"), repository.cityName(query))
        coVerify(exactly = 0) { weather.weather(any(), any()) }
    }

    @Test
    fun `no city is an error`() = runTest {
        coEvery { weather.city(query) } throws RuntimeException("Network error")
        assertEquals(Result.Error("Network error"), repository.cityName(query))
    }
}
