package al.bruno.weather.presentation.onboarding

import al.bruno.domain.weather.model.DefaultCity
import al.bruno.domain.weather.model.WeatherModel
import al.bruno.domain.weather.repository.SettingsRepository
import al.bruno.domain.weather.usecase.IsOnboardingDoneUseCase
import al.bruno.domain.weather.usecase.SetOnboardingDoneUseCase
import al.bruno.weather.core.analytics.InMemoryAnalyticsHistory
import al.bruno.weather.core.analytics.LoggingAnalyticsService
import al.bruno.weather.core.analytics.buildAnalytics
import al.bruno.weather.core.logging.Logging
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class OnboardingViewModelTest {

    private class FakeSettings(
        private val isDone: suspend () -> Boolean,
        private val onSave: () -> Unit = {},
    ) : SettingsRepository {
        override suspend fun isOnboardingDone() = isDone()
        override suspend fun setOnboardingDone() = onSave()
        override val defaultCity = emptyFlow<DefaultCity?>()
        override suspend fun getDefaultCity(): DefaultCity? = null
        override suspend fun setDefaultCity(city: DefaultCity?) = Unit
        override val largeTemperature = emptyFlow<Boolean>()
        override suspend fun setLargeTemperature(large: Boolean) = Unit
        override val weatherModel = emptyFlow<WeatherModel>()
        override suspend fun setWeatherModel(model: WeatherModel) = Unit
    }

    private val history = InMemoryAnalyticsHistory()
    private val analytics = buildAnalytics { service(LoggingAnalyticsService(Logging.NONE)); history(history) }

    private fun viewModel(settings: SettingsRepository) =
        OnboardingViewModel(IsOnboardingDoneUseCase(settings), SetOnboardingDoneUseCase(settings), analytics)

    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `nothing shows until the saved value is read`() {
        assertEquals(null, viewModel(FakeSettings({ awaitCancellation() })).showOnboarding.value)
    }

    @Test
    fun `shows on the first start and is saved when finished`() {
        var done = false
        val viewModel = viewModel(FakeSettings({ done }) { done = true })
        assertEquals(true, viewModel.showOnboarding.value)

        viewModel.finish()

        assertEquals(false, viewModel.showOnboarding.value)
        assertEquals(true, done)
    }

    @Test
    fun `is skipped once finished, or when settings can't be read`() {
        assertEquals(false, viewModel(FakeSettings({ true })).showOnboarding.value)
        assertEquals(false, viewModel(FakeSettings({ throw IOException() })).showOnboarding.value)
    }

    @Test
    fun `sends the steps of the onboarding, and nothing once it is finished`() {
        viewModel(FakeSettings({ true }))
        assertEquals(emptyList<String>(), history.events().map { it.name })

        val viewModel = viewModel(FakeSettings({ false }))
        viewModel.onLocationAnswered(granted = false)
        viewModel.finish()

        val sent = history.events().reversed().map { it.name to it.properties }
        val none = emptyMap<String, String>()
        assertEquals(
            listOf(
                "onboarding_started" to none,
                "onboarding_location_answered" to mapOf("granted" to "false"),
                "onboarding_finished" to none,
            ),
            sent,
        )
    }

    @Test
    fun `finishes even when saving fails`() {
        val viewModel = viewModel(FakeSettings({ false }) { throw IOException() })
        viewModel.finish()
        assertEquals(false, viewModel.showOnboarding.value)
    }
}
