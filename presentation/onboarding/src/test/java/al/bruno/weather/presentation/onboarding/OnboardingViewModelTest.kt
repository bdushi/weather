package al.bruno.weather.presentation.onboarding

import al.bruno.domain.weather.repository.SettingsRepository
import al.bruno.domain.weather.usecase.GetOnboardingDoneUseCase
import al.bruno.domain.weather.usecase.SetOnboardingDoneUseCase
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flow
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
        override val onboardingDone: Flow<Boolean>,
        private val onSave: () -> Unit = {},
    ) : SettingsRepository {
        override suspend fun setOnboardingDone() = onSave()
        override val defaultCity = emptyFlow<String?>()
        override suspend fun setDefaultCity(city: String?) = Unit
        override val largeTemperature = emptyFlow<Boolean>()
        override suspend fun setLargeTemperature(large: Boolean) = Unit
    }

    private fun viewModel(settings: SettingsRepository) =
        OnboardingViewModel(GetOnboardingDoneUseCase(settings), SetOnboardingDoneUseCase(settings))

    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `nothing shows until the saved value is read`() {
        assertEquals(null, viewModel(FakeSettings(emptyFlow())).showOnboarding.value)
    }

    @Test
    fun `shows on the first start and is saved when finished`() {
        val done = MutableStateFlow(false)
        val viewModel = viewModel(FakeSettings(done) { done.value = true })
        assertEquals(true, viewModel.showOnboarding.value)

        viewModel.finish()

        assertEquals(false, viewModel.showOnboarding.value)
        assertEquals(true, done.value)
    }

    @Test
    fun `is skipped once finished, or when settings can't be read`() {
        assertEquals(false, viewModel(FakeSettings(MutableStateFlow(true))).showOnboarding.value)
        assertEquals(false, viewModel(FakeSettings(flow { throw IOException() })).showOnboarding.value)
    }

    @Test
    fun `finishes even when saving fails`() {
        val viewModel = viewModel(FakeSettings(MutableStateFlow(false)) { throw IOException() })
        viewModel.finish()
        assertEquals(false, viewModel.showOnboarding.value)
    }
}
