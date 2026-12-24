package al.bruno.weather.presentation.onboarding

import al.bruno.domain.weather.usecase.IsOnboardingDoneUseCase
import al.bruno.domain.weather.usecase.SetOnboardingDoneUseCase
import al.bruno.weather.core.analytics.Analytics
import al.bruno.weather.core.analytics.invoke
import al.bruno.weather.core.common.orElse
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.koin.core.annotation.KoinViewModel

/**
 * Decides whether to show the onboarding: only until it has been finished once.
 *
 * @property showOnboarding Null until the saved value has been read.
 */
@KoinViewModel
class OnboardingViewModel(
    private val isOnboardingDoneUseCase: IsOnboardingDoneUseCase,
    private val setOnboardingDoneUseCase: SetOnboardingDoneUseCase,
    private val analytics: Analytics,
) : ViewModel() {

    private val _showOnboarding = MutableStateFlow<Boolean?>(null)

    val showOnboarding: StateFlow<Boolean?> = _showOnboarding.asStateFlow()

    init {
        viewModelScope.launch {
            // Unreadable settings: go straight to the weather
            _showOnboarding.value = orElse(false) { !isOnboardingDoneUseCase() }
            if (_showOnboarding.value == true) analytics(OnboardingAnalyticsEvent.Started)
        }
    }

    fun onLocationAnswered(granted: Boolean) =
        analytics(OnboardingAnalyticsEvent.LocationAnswered(granted))

    fun finish() {
        _showOnboarding.value = false
        analytics(OnboardingAnalyticsEvent.Finished)
        viewModelScope.launch {
            // Not critical if it fails: the onboarding shows once more next time.
            orElse(Unit) { setOnboardingDoneUseCase() }
        }
    }
}
