package al.bruno.subscription.presentation

import al.bruno.subscription.domain.model.FREE_QUESTIONS_A_DAY
import al.bruno.subscription.domain.model.SubscriptionOffer
import al.bruno.subscription.domain.model.SubscriptionPeriod
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel

/**
 * The subscription, for the places around the assistant. [SubscriptionSheet] has to be somewhere above them.
 *
 * @property price The first offer, like "€0.99 a month". Null when nothing is sold.
 * @property isActive Whether the user has it.
 */
data class SubscriptionPlan(val price: String?, val isActive: Boolean, val open: (SubscriptionPlace) -> Unit)

@Composable
fun subscriptionPlan(): SubscriptionPlan {
    val viewModel: SubscriptionViewModel = koinViewModel()
    val state by viewModel.state.collectAsStateWithLifecycle()
    return SubscriptionPlan(
        price = state.offers.firstOrNull()?.label(),
        isActive = state.isActive,
        open = { viewModel.sendEvent(SubscriptionUIEvent.OnOpen(it)) },
    )
}

@Composable
internal fun SubscriptionOffer.label(): String = when (period) {
    SubscriptionPeriod.MONTH -> stringResource(R.string.subscription_month, price)
    SubscriptionPeriod.YEAR -> stringResource(R.string.subscription_year, price)
}

/** What is free and what isn't, in one line, and a way to the plan. Nothing when nothing is sold. */
@Composable
fun SubscriptionHint(plan: SubscriptionPlan, modifier: Modifier = Modifier) {
    if (plan.price == null) return
    Column(modifier) {
        Text(
            text = stringResource(R.string.subscription_hint, FREE_QUESTIONS_A_DAY, plan.price),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        SeePlanButton { plan.open(SubscriptionPlace.ONBOARDING) }
    }
}

/**
 * Below the message that today's questions are used.
 *
 * @param onSubscribed Called when the user subscribes while this is shown.
 */
@Composable
fun SubscriptionLimitAction(onSubscribed: () -> Unit) {
    val plan = subscriptionPlan()
    var wasOffered by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(plan.price, plan.isActive) {
        if (plan.price != null) wasOffered = true
        if (plan.isActive && wasOffered) {
            wasOffered = false
            onSubscribed()
        }
    }
    if (plan.price != null) SeePlanButton { plan.open(SubscriptionPlace.LIMIT) }
}

/** Stands out from the text around it, but not as much as the main button of a screen. */
@Composable
private fun SeePlanButton(onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.onSurface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface),
        modifier = Modifier.padding(top = 8.dp).heightIn(min = 48.dp),
    ) {
        Text(stringResource(R.string.subscription_see))
    }
}
