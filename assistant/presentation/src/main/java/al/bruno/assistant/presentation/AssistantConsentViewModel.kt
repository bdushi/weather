package al.bruno.assistant.presentation

import al.bruno.assistant.domain.model.AssistantConsent
import al.bruno.assistant.domain.usecase.ObserveAssistantConsentUseCase
import al.bruno.assistant.domain.usecase.SetAssistantConsentUseCase
import al.bruno.weather.core.analytics.Analytics
import al.bruno.weather.core.analytics.invoke
import al.bruno.weather.core.common.orElse
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.koin.core.annotation.KoinViewModel

/** The consent for the screens around the assistant: they ask for it, change it, or only show the way to the assistant. */
@KoinViewModel
class AssistantConsentViewModel internal constructor(
    observeConsent: ObserveAssistantConsentUseCase,
    private val setConsent: SetAssistantConsentUseCase,
    private val analytics: Analytics,
) : ViewModel() {

    val consent: StateFlow<AssistantConsent> = observeConsent().stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = AssistantConsent.LOADING,
    )

    fun answer(agreed: Boolean) {
        if (consent.value == if (agreed) AssistantConsent.AGREED else AssistantConsent.REFUSED) return
        analytics(AssistantAnalyticsEvent.consent(agreed))
        viewModelScope.launch { orElse(Unit) { setConsent(agreed) } }
    }
}
