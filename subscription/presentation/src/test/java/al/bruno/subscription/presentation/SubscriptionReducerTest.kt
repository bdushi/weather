package al.bruno.subscription.presentation

import al.bruno.subscription.domain.model.PurchaseResult
import al.bruno.subscription.domain.model.Subscription
import al.bruno.subscription.domain.model.SubscriptionOffer
import al.bruno.subscription.domain.model.SubscriptionPeriod
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SubscriptionReducerTest {

    private val offered = SubscriptionUIState(Subscription.Offered(listOf(SubscriptionOffer(SubscriptionPeriod.MONTH, "€0.99"))))
    private val buy = SubscriptionUIEvent.OnBuy(SubscriptionPlace.LIMIT, SubscriptionPeriod.MONTH)
    private val open = offered.after(SubscriptionUIEvent.OnOpen(SubscriptionPlace.LIMIT))

    private fun SubscriptionUIState.after(vararg events: SubscriptionUIEvent) =
        events.fold(this) { state, event -> SubscriptionReducer.reduce(state, event).state }

    private fun SubscriptionUIState.commands(event: SubscriptionUIEvent) = SubscriptionReducer.reduce(this, event).commands

    @Test
    fun `the sheet only opens when the user asks for it, and there is something to buy`() {
        val changed = SubscriptionUIEvent.Changed(offered.subscription)
        assertEquals(null, SubscriptionUIState().after(SubscriptionUIEvent.OnShown, changed).openFrom)
        assertEquals(SubscriptionPlace.LIMIT, open.openFrom)
        listOf(Subscription.Loading, Subscription.Unavailable, Subscription.Active("token")).forEach {
            assertEquals(null, SubscriptionUIState(it).after(SubscriptionUIEvent.OnOpen(SubscriptionPlace.SETTINGS)).openFrom)
        }
    }

    @Test
    fun `buying opens the store once, after the sheet has closed`() {
        val closed = open.after(SubscriptionUIEvent.OnDismiss)
        assertEquals(listOf(SubscriptionCommand.Buy(SubscriptionPlace.LIMIT, SubscriptionPeriod.MONTH)), closed.commands(buy))
        val buying = closed.after(buy)
        assertTrue(buying.commands(buy).isEmpty())
        assertEquals(null, buying.after(SubscriptionUIEvent.OnOpen(SubscriptionPlace.SETTINGS)).openFrom)
    }

    @Test
    fun `only a problem opens the sheet again`() {
        val buying = open.after(SubscriptionUIEvent.OnDismiss, buy)
        fun ended(result: PurchaseResult) = buying.after(SubscriptionUIEvent.PurchaseEnded(SubscriptionPlace.LIMIT, result))
        assertEquals(PurchaseResult.FAILED, ended(PurchaseResult.FAILED).problem)
        assertEquals(PurchaseResult.PENDING, ended(PurchaseResult.PENDING).problem)
        assertEquals(offered, ended(PurchaseResult.CANCELED))
        assertEquals(offered, ended(PurchaseResult.BOUGHT))
        assertEquals(offered, ended(PurchaseResult.FAILED).after(SubscriptionUIEvent.OnDismiss))
    }

    @Test
    fun `the sheet closes when a purchase from somewhere else arrives`() {
        val state = open.after(SubscriptionUIEvent.Changed(Subscription.Active("token")))
        assertEquals(null, state.openFrom)
        assertTrue(state.isActive)
    }
}
