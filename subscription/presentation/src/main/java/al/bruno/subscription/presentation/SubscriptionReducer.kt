package al.bruno.subscription.presentation

import al.bruno.subscription.domain.model.PurchaseResult
import al.bruno.subscription.presentation.SubscriptionCommand.Track
import al.bruno.weather.core.viewmodel.Next
import al.bruno.weather.core.viewmodel.Reducer

/** The subscription's complete behavior. Pure: no I/O, no coroutines. */
internal object SubscriptionReducer :
    Reducer<SubscriptionUIState, SubscriptionUIEvent, SubscriptionUIEffect, SubscriptionCommand> {

    override fun reduce(
        state: SubscriptionUIState,
        event: SubscriptionUIEvent,
    ): Next<SubscriptionUIState, SubscriptionUIEffect, SubscriptionCommand> = when (event) {
        SubscriptionUIEvent.OnShown -> Next(state, commands = listOf(SubscriptionCommand.Refresh))

        is SubscriptionUIEvent.OnOpen ->
            if (state.offers.isEmpty() || state.openFrom != null || state.isBuying) Next(state)
            else Next(
                state.copy(openFrom = event.from, problem = null),
                commands = listOf(Track(SubscriptionAnalyticsEvent.Opened(event.from))),
            )

        SubscriptionUIEvent.OnDismiss -> Next(state.copy(openFrom = null, problem = null))

        is SubscriptionUIEvent.OnBuy ->
            if (state.offers.isEmpty() || state.isBuying) Next(state)
            else Next(
                state.copy(openFrom = null, isBuying = true, problem = null),
                commands = listOf(SubscriptionCommand.Buy(event.from, event.period)),
            )

        is SubscriptionUIEvent.Changed -> {
            val next = state.copy(subscription = event.subscription)
            Next(if (next.offers.isEmpty()) next.copy(openFrom = null, problem = null) else next)
        }

        is SubscriptionUIEvent.PurchaseEnded -> {
            val ended = state.copy(isBuying = false)
            val hasProblem = event.result == PurchaseResult.FAILED || event.result == PurchaseResult.PENDING
            Next(
                if (hasProblem && state.offers.isNotEmpty()) ended.copy(openFrom = event.from, problem = event.result) else ended,
                commands = listOf(Track(SubscriptionAnalyticsEvent.Ended(event.from, event.result))),
            )
        }
    }
}
