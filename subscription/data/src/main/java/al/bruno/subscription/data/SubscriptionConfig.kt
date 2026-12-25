package al.bruno.subscription.data

/**
 * Provided by the app that sells the subscription.
 *
 * @property app The name of the app in the server's `apps.js`.
 * @property url The address of the server, which checks what was bought.
 * @property product The id of the subscription in the store.
 */
data class SubscriptionConfig(val app: String, val url: String, val product: String, val shop: Shop)

/**
 * - [NONE]: Nothing is sold.
 * - [TEST]: Pretends to be a store, without any money. Only in debug builds.
 */
enum class Shop { NONE, TEST, GOOGLE_PLAY }
