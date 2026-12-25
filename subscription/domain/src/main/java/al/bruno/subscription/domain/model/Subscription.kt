package al.bruno.subscription.domain.model

/**
 * - [Loading]: Not known yet.
 * - [Unavailable]: Can't be bought here: this build doesn't sell it, or there is no store on the phone.
 * - [Offered]: Can be bought.
 * - [Active]: Was bought. Its token proves it to the server.
 */
sealed interface Subscription {
    data object Loading : Subscription
    data object Unavailable : Subscription
    data class Offered(val offers: List<SubscriptionOffer>) : Subscription
    data class Active(val token: String) : Subscription
}

/** @property price As the store writes it, in the user's currency and with taxes. */
data class SubscriptionOffer(val period: SubscriptionPeriod, val price: String)

enum class SubscriptionPeriod { MONTH, YEAR }

/** - [PENDING]: The store is still waiting for the money, for example when it is paid in cash. */
enum class PurchaseResult { BOUGHT, PENDING, CANCELED, FAILED }
