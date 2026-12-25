package al.bruno.weather.presentation.settings.model

import al.bruno.domain.weather.model.DefaultCity
import al.bruno.domain.weather.model.WeatherModel
import al.bruno.domain.weather.repository.SettingsRepository
import al.bruno.domain.weather.usecase.ObserveWeatherModelUseCase
import al.bruno.domain.weather.usecase.SetWeatherModelUseCase
import al.bruno.weather.core.analytics.InMemoryAnalyticsHistory
import al.bruno.weather.core.analytics.LoggingAnalyticsService
import al.bruno.weather.core.analytics.buildAnalytics
import al.bruno.weather.core.logging.Logging
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class WeatherModelViewModelTest {

    private class FakeSettings : SettingsRepository {
        override val weatherModel = MutableStateFlow(WeatherModel.ECMWF)
        override suspend fun setWeatherModel(model: WeatherModel) { weatherModel.value = model }
        override val largeTemperature: Flow<Boolean> = flowOf(true)
        override suspend fun setLargeTemperature(large: Boolean) = Unit
        override suspend fun isOnboardingDone() = true
        override suspend fun setOnboardingDone() = Unit
        override val defaultCity: Flow<DefaultCity?> = flowOf(null)
        override suspend fun getDefaultCity(): DefaultCity? = null
        override suspend fun setDefaultCity(city: DefaultCity?) = Unit
    }

    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `saves and sends each change once`() {
        val history = InMemoryAnalyticsHistory()
        val analytics = buildAnalytics { service(LoggingAnalyticsService(Logging.NONE)); history(history) }
        val settings = FakeSettings()
        val viewModel = WeatherModelViewModel(ObserveWeatherModelUseCase(settings), SetWeatherModelUseCase(settings), analytics)

        repeat(2) { viewModel.select(WeatherModel.MET_OFFICE) }

        assertEquals(WeatherModel.MET_OFFICE, viewModel.selected.value)
        assertEquals(listOf("weather_model_changed" to mapOf("model" to "met_office")), history.events().map { it.name to it.properties })
    }
}
