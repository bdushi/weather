package al.bruno.weather.data

import al.bruno.domain.weather.model.Result
import al.bruno.domain.weather.model.WeatherModel
import al.bruno.domain.weather.repository.SettingsRepository
import al.bruno.weather.data.network.PlaceNetworkDataSource
import al.bruno.weather.data.network.WeatherNetworkDataSource
import al.bruno.weather.data.network.model.CoordinatesResponse
import al.bruno.weather.data.network.model.PlaceResponse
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
    private val place = PlaceResponse(CoordinatesResponse(lon = 19.89, lat = 40.01), id = 1, name = "Piqeras")
    private val places = mockk<PlaceNetworkDataSource> { coEvery { place(query) } returns place }
    private val weather = mockk<WeatherNetworkDataSource>()
    private val settings = mockk<SettingsRepository> { every { weatherModel } returns flowOf(WeatherModel.GFS) }
    private val repository = WeatherRepositoryImpl(places, weather, settings)

    @Test
    fun `the chosen model is asked, and no other when it fails`() = runTest {
        coEvery { weather.weather(any(), any()) } throws RuntimeException("Network error")
        assertEquals(Result.Error("Network error"), repository.weather(query))
        coVerify(exactly = 1) { weather.weather(any(), any()) }
        coVerify { weather.weather(place.coordinates, WeatherModel.GFS) }
    }

    @Test
    fun `the name of a city needs no weather`() = runTest {
        assertEquals(Result.Success("Piqeras"), repository.cityName(query))
        coVerify(exactly = 0) { weather.weather(any(), any()) }
    }

    @Test
    fun `no city is an error`() = runTest {
        coEvery { places.place(query) } throws RuntimeException("Network error")
        assertEquals(Result.Error("Network error"), repository.cityName(query))
    }
}
