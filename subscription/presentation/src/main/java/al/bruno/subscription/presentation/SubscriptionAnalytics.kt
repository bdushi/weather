package al.bruno.subscription.presentation

import al.bruno.subscription.domain.model.PurchaseResult
import al.bruno.weather.core.analytics.Event
import al.bruno.weather.core.analytics.EventConfiguration

/** The subscription's events. None has the price, or anything about the purchase or the user. */
internal sealed class SubscriptionAnalyticsEvent(override val name: String) : Event {

    data class Opened(val from: SubscriptionPlace) : SubscriptionAnalyticsEvent("subscription_opened") {
        override val configuration: EventConfiguration = { set("from", from.name.lowercase()) }
    }

    data class Ended(val from: SubscriptionPlace, val result: PurchaseResult) : SubscriptionAnalyticsEvent("subscription_ended") {
        override val configuration: EventConfiguration = {
            set("from", from.name.lowercase())
            set("result", result.name.lowercase())
        }
    }
}
