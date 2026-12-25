package al.bruno.subscription.presentation

import al.bruno.subscription.domain.model.PurchaseResult
import al.bruno.subscription.domain.model.Subscription
import al.bruno.subscription.domain.model.SubscriptionOffer
import al.bruno.subscription.domain.model.SubscriptionPeriod
import al.bruno.weather.core.viewmodel.Latest
import al.bruno.weather.core.viewmodel.UIEffect
import al.bruno.weather.core.viewmodel.UIEvent
import al.bruno.weather.core.viewmodel.UIState

/** Where the user opened the subscription from. */
enum class SubscriptionPlace { ONBOARDING, LIMIT, SETTINGS }

/**
 * @property openFrom Null while the sheet is closed.
 * @property isBuying The store is open, so nothing else can be bought.
 * @property problem Why the last try didn't end with a subscription: [PurchaseResult.FAILED] or [PurchaseResult.PENDING].
 */
data class SubscriptionUIState(
    val subscription: Subscription = Subscription.Loading,
    val openFrom: SubscriptionPlace? = null,
    val isBuying: Boolean = false,
    val problem: PurchaseResult? = null,
) : UIState {
    val offers: List<SubscriptionOffer> get() = (subscription as? Subscription.Offered)?.offers.orEmpty()
    val isActive: Boolean get() = subscription is Subscription.Active
}

/**
 * - [OnShown]: The app came to the front, maybe after the user changed something in the store.
 * - [OnOpen]: The only way to the sheet.
 * - [OnBuy]: Comes after [OnDismiss], as the sheet closes first.
 */
sealed interface SubscriptionUIEvent : UIEvent {
    data object OnShown : SubscriptionUIEvent
    data class OnOpen(val from: SubscriptionPlace) : SubscriptionUIEvent
    data object OnDismiss : SubscriptionUIEvent
    data class OnBuy(val from: SubscriptionPlace, val period: SubscriptionPeriod) : SubscriptionUIEvent

    data class Changed(val subscription: Subscription) : SubscriptionUIEvent
    data class PurchaseEnded(val from: SubscriptionPlace, val result: PurchaseResult) : SubscriptionUIEvent
}

/** The subscription has no one-shot effects. */
sealed interface SubscriptionUIEffect : UIEffect

internal sealed interface SubscriptionCommand {
    data class Track(val event: SubscriptionAnalyticsEvent) : SubscriptionCommand
    data object Refresh : SubscriptionCommand, Latest
    data class Buy(val from: SubscriptionPlace, val period: SubscriptionPeriod) : SubscriptionCommand
}
