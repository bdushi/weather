package al.bruno.weather.data

import al.bruno.domain.weather.model.CitySuggestion
import al.bruno.domain.weather.model.Coordinates
import al.bruno.weather.data.network.CitySuggestionNetworkDataSource
import al.bruno.weather.data.network.model.CitySuggestionResponse
import al.bruno.weather.data.network.model.CitySuggestionsResponse
import al.bruno.weather.data.repository.CitySuggestionRepositoryImpl
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class CitySuggestionRepositoryTest {

    private val dataSource = mockk<CitySuggestionNetworkDataSource>()
    private val repository = CitySuggestionRepositoryImpl(dataSource)

    private fun found(vararg places: CitySuggestionResponse) {
        coEvery { dataSource.suggestions("abc", any()) } returns CitySuggestionsResponse(places.toList())
    }

    private fun place(name: String, region: String? = null, country: String? = null, code: String = "PPL") =
        CitySuggestionResponse(name, latitude = 1.5, longitude = 2.5, featureCode = code, region = region, country = country)

    private fun city(name: String, region: String) = CitySuggestion(name, region, Coordinates(lon = 2.5, lat = 1.5))

    @Test
    fun `the region tells cities apart, and does not repeat the name`() = runTest {
        found(place("London", "Ontario", "Canada"), place("Tirana", "Tirana", "Albania", code = "PPLC"), place("Lo"))
        assertEquals(
            listOf(city("London", "Ontario, Canada"), city("Tirana", "Albania"), city("Lo", "")),
            repository.suggestions("abc"),
        )
    }

    @Test
    fun `countries and doubles are left out, and at most five are kept`() = runTest {
        val cities = List(7) { place("Rome$it", country = "Italia") }
        found(place("Romania", country = "Romania", code = "PCLI"), cities[0], *cities.toTypedArray())
        assertEquals(List(5) { city("Rome$it", "Italia") }, repository.suggestions("abc"))
    }
}
