package al.bruno.weather.presentation.onboarding

import al.bruno.domain.weather.usecase.GetOnboardingDoneUseCase
import al.bruno.domain.weather.usecase.SetOnboardingDoneUseCase
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.koin.core.annotation.KoinViewModel

/** Decides whether to show the onboarding: only until it has been finished once. */
@KoinViewModel
class OnboardingViewModel(
    getOnboardingDoneUseCase: GetOnboardingDoneUseCase,
    private val setOnboardingDoneUseCase: SetOnboardingDoneUseCase,
) : ViewModel() {

    /** Finished in this session, even if saving it fails. */
    private val finished = MutableStateFlow(false)

    /** Null until the saved value has been read. */
    val showOnboarding: StateFlow<Boolean?> = combine<Boolean, Boolean, Boolean?>(
        finished,
        // Unreadable settings: go straight to the weather
        getOnboardingDoneUseCase().catch { emit(true) },
    ) { finished, done -> !finished && !done }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    fun finish() {
        finished.value = true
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
