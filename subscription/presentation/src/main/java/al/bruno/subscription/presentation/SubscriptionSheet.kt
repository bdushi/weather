package al.bruno.subscription.presentation

import al.bruno.subscription.domain.model.FREE_QUESTIONS_A_DAY
import al.bruno.subscription.domain.model.PurchaseResult
import al.bruno.subscription.domain.model.SUBSCRIBER_QUESTIONS_A_DAY
import al.bruno.subscription.domain.model.SubscriptionOffer
import al.bruno.subscription.domain.model.SubscriptionPeriod
import al.bruno.weather.presentation.ui.SelectionCards
import al.bruno.weather.presentation.ui.SelectionSheet
import al.bruno.weather.presentation.ui.preview.WeatherPreviewTheme
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel

/** The one sheet of the app that sells the subscription. Only opens through [SubscriptionPlan.open], never by itself. */
@Composable
fun SubscriptionSheet() {
    val viewModel: SubscriptionViewModel = koinViewModel()
    val state by viewModel.state.collectAsStateWithLifecycle()
    LifecycleResumeEffect(viewModel) {
        viewModel.sendEvent(SubscriptionUIEvent.OnShown)
        onPauseOrDispose {}
    }
    val from = state.openFrom ?: return
    SelectionSheet(
        title = stringResource(R.string.subscription_title),
        text = subscriptionText(state.problem),
        options = shownOffers(state.offers, state.problem),
        selected = null,
        label = { it?.label().orEmpty() },
        onSelect = { offer -> if (offer != null) viewModel.sendEvent(SubscriptionUIEvent.OnBuy(from, offer.period)) },
        onDismiss = { viewModel.sendEvent(SubscriptionUIEvent.OnDismiss) },
    )
}

/** While the store waits for the money, buying again would cost twice. */
private fun shownOffers(offers: List<SubscriptionOffer>, problem: PurchaseResult?): List<SubscriptionOffer?> =
    if (problem == PurchaseResult.PENDING) emptyList() else offers

@Composable
private fun subscriptionText(problem: PurchaseResult?): String = when (problem) {
    PurchaseResult.PENDING -> stringResource(R.string.subscription_pending)
    PurchaseResult.FAILED -> stringResource(R.string.subscription_failed)
    else -> listOf(
        stringResource(R.string.subscription_text, SUBSCRIBER_QUESTIONS_A_DAY, FREE_QUESTIONS_A_DAY),
        stringResource(R.string.subscription_terms),
    ).joinToString("\n\n")
}

@PreviewLightDark
@Composable
private fun SubscriptionCardsPreview() {
    WeatherPreviewTheme {
        Box(Modifier.background(MaterialTheme.colorScheme.scrim.copy(alpha = 0.32f)).padding(top = 16.dp)) {
            SelectionCards(
                title = stringResource(R.string.subscription_title),
                text = subscriptionText(problem = null),
                options = listOf(
                    SubscriptionOffer(SubscriptionPeriod.MONTH, "€0.99"),
                    SubscriptionOffer(SubscriptionPeriod.YEAR, "€9.99"),
                ),
                selected = null,
                label = { it?.label().orEmpty() },
                onSelect = {},
                onCancel = {},
            )
        }
    }
}
