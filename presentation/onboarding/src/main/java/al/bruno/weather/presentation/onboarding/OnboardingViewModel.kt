package al.bruno.weather.presentation.onboarding

import al.bruno.domain.weather.usecase.IsOnboardingDoneUseCase
import al.bruno.domain.weather.usecase.SetOnboardingDoneUseCase
import al.bruno.weather.core.analytics.Analytics
import al.bruno.weather.core.analytics.invoke
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.koin.core.annotation.KoinViewModel

/** Decides whether to show the onboarding: only until it has been finished once. */
@KoinViewModel
class OnboardingViewModel(
    private val isOnboardingDoneUseCase: IsOnboardingDoneUseCase,
    private val setOnboardingDoneUseCase: SetOnboardingDoneUseCase,
    private val analytics: Analytics,
) : ViewModel() {

    private val _showOnboarding = MutableStateFlow<Boolean?>(null)

    /** Null until the saved value has been read. */
    val showOnboarding: StateFlow<Boolean?> = _showOnboarding.asStateFlow()

    init {
        viewModelScope.launch {
            _showOnboarding.value = try {
                !isOnboardingDoneUseCase()
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                false // Unreadable settings: go straight to the weather
            }
            if (_showOnboarding.value == true) analytics(OnboardingAnalyticsEvent.Started)
        }
    }

    fun onLocationAnswered(granted: Boolean) =
        analytics(OnboardingAnalyticsEvent.LocationAnswered(granted))

    fun finish() {
        _showOnboarding.value = false
        analytics(OnboardingAnalyticsEvent.Finished)
        viewModelScope.launch {
            try {
                setOnboardingDoneUseCase()
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // Not critical: the onboarding shows once more next time.
            }
        }
    }
}
