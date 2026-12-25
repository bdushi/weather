package al.bruno.assistant.presentation

import al.bruno.assistant.domain.model.AssistantError
import al.bruno.weather.core.analytics.Event
import al.bruno.weather.core.analytics.EventConfiguration

/** The assistant's events. None has a question, an answer or the context. */
internal sealed class AssistantAnalyticsEvent(override val name: String) : Event {
    data object ConsentGiven : AssistantAnalyticsEvent("assistant_consent_given")
    data object ConsentRefused : AssistantAnalyticsEvent("assistant_consent_refused")
    data object Asked : AssistantAnalyticsEvent("assistant_asked")
    data object Answered : AssistantAnalyticsEvent("assistant_answered")

    data class Failed(val error: AssistantError) : AssistantAnalyticsEvent("assistant_failed") {
        override val configuration: EventConfiguration = { set("reason", error.name.lowercase()) }
    }

    companion object {
        fun consent(agreed: Boolean) = if (agreed) ConsentGiven else ConsentRefused
    }
}
