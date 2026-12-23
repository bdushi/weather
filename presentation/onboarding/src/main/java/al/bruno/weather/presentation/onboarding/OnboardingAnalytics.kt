package al.bruno.weather.presentation.onboarding

import al.bruno.weather.core.analytics.Event
import al.bruno.weather.core.analytics.EventConfiguration

/** The onboarding's events. */
internal sealed class OnboardingAnalyticsEvent(override val name: String) : Event {

    data object Started : OnboardingAnalyticsEvent("onboarding_started")
    data object Finished : OnboardingAnalyticsEvent("onboarding_finished")

    data class LocationAnswered(val granted: Boolean) : OnboardingAnalyticsEvent("onboarding_location_answered") {
        override val configuration: EventConfiguration = { set("granted", granted) }
    }
}
