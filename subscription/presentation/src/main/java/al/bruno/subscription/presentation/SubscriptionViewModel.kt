package al.bruno.subscription.presentation

import al.bruno.subscription.domain.usecase.BuySubscriptionUseCase
import al.bruno.subscription.domain.usecase.ObserveSubscriptionUseCase
import al.bruno.subscription.domain.usecase.RefreshSubscriptionUseCase
import al.bruno.weather.core.analytics.Analytics
import al.bruno.weather.core.analytics.invoke
import al.bruno.weather.core.viewmodel.MviViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import org.koin.core.annotation.KoinViewModel

/** Executor for the subscription. Every decision lives in [SubscriptionReducer]. */
@KoinViewModel
internal class SubscriptionViewModel(
    observeSubscription: ObserveSubscriptionUseCase,
    private val refreshSubscription: RefreshSubscriptionUseCase,
    private val buySubscription: BuySubscriptionUseCase,
    private val analytics: Analytics,
) : MviViewModel<SubscriptionUIState, SubscriptionUIEvent, SubscriptionUIEffect, SubscriptionCommand>(
    initialState = SubscriptionUIState(),
    reducer = SubscriptionReducer,
    debugChecks = BuildConfig.DEBUG,
) {
    init {
        viewModelScope.launch { observeSubscription().collect { sendEvent(SubscriptionUIEvent.Changed(it)) } }
    }

    override suspend fun execute(command: SubscriptionCommand) {
        when (command) {
            is SubscriptionCommand.Track -> analytics(command.event)
            SubscriptionCommand.Refresh -> refreshSubscription()
            is SubscriptionCommand.Buy ->
                sendEvent(SubscriptionUIEvent.PurchaseEnded(command.from, buySubscription(command.period)))
        }
    }
}
