package al.bruno.weather.presentation.onboarding

import al.bruno.assistant.presentation.R as AssistantR
import al.bruno.assistant.presentation.Spark
import al.bruno.subscription.presentation.SubscriptionHint
import al.bruno.subscription.presentation.SubscriptionPlan
import al.bruno.weather.presentation.settings.city.CitySelection
import al.bruno.weather.presentation.settings.city.CityUIEvent
import al.bruno.weather.presentation.settings.city.CityUIState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

private const val WELCOME_TEMPERATURE = 21

/** A big temperature that counts up when the app opens. */
@Composable
internal fun WelcomePage() {
    val isPreview = LocalInspectionMode.current
    val temperature = remember { Animatable(if (isPreview) WELCOME_TEMPERATURE.toFloat() else 0f) }
    LaunchedEffect(Unit) {
        temperature.animateTo(WELCOME_TEMPERATURE.toFloat(), tween(durationMillis = 1200, easing = FastOutSlowInEasing))
    }
    PageLayout(
        title = stringResource(R.string.welcome_title),
        text = stringResource(R.string.welcome_text),
    ) {
        BigTemperature(temperature.value.roundToInt())
    }
}

/** Made-up hours to practice on: hour of the day (null for now) and temperature. */
private val sampleHours = listOf(null to 9, 13 to 14, 16 to 12, 19 to 7, 22 to -2)

/** A small forecast to play with, which works like the one on the weather screen. */
@Composable
internal fun TimePage() {
    var selected by rememberSaveable { mutableIntStateOf(0) }
    val haptics = LocalHapticFeedback.current
    val select: (Int) -> Unit = { index ->
        if (index != selected) {
            selected = index
            haptics.performHapticFeedback(HapticFeedbackType.SegmentFrequentTick)
        }
    }
    val temperature by animateIntAsState(sampleHours[selected].second, tween(300), label = "temperature")
    PageLayout(
        title = stringResource(R.string.time_title),
        text = stringResource(R.string.time_text),
    ) {
        BigTemperature(temperature)
        HorizontalDivider()
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .pointerInput(Unit) {
                    fun selectAt(x: Float) =
                        select((x / size.width * sampleHours.size).toInt().coerceIn(sampleHours.indices))
                    // Reacts from the first touch and uses up every move, so the pager never takes over
                    awaitEachGesture {
                        val down = awaitFirstDown()
                        selectAt(down.position.x)
                        drag(down.id) { change ->
                            change.consume()
                            selectAt(change.position.x)
                        }
                    }
                }
        ) {
            sampleHours.forEachIndexed { index, (hour, degrees) ->
                val alpha by animateFloatAsState(if (index == selected) 1f else 0.45f, label = "hour")
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .graphicsLayer { this.alpha = alpha }
                        // Touches are handled by the row; this is for screen readers
                        .semantics(mergeDescendants = true) {
                            this.selected = index == selected
                            onClick { select(index); true }
                        }
                        .padding(vertical = 20.dp)
                ) {
                    Text(
                        text = hour?.let { "$it:00" } ?: stringResource(R.string.now),
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 1,
                    )
                    Text(
                        text = stringResource(R.string.degrees, degrees),
                        style = MaterialTheme.typography.titleMedium,
                    )
                }
            }
        }
    }
}

/**
 * What the assistant is for, with an example, and below it what the user agrees to.
 *
 * @param plan Only shown after the user agreed, in place of the notice: paying has nothing to do with the consent. Null
 * before that, or when nothing is sold.
 */
@Composable
internal fun AssistantPage(notice: List<String>, plan: SubscriptionPlan?) {
    PageLayout(
        title = stringResource(R.string.plan_title),
        text = stringResource(R.string.plan_text),
        details = if (plan == null) notice + stringResource(AssistantR.string.assistant_change) else emptyList(),
        footer = { if (plan != null) SubscriptionHint(plan, Modifier.padding(top = 24.dp)) },
    ) {
        Icon(imageVector = Spark, contentDescription = null, modifier = Modifier.size(72.dp).offset(x = (-4).dp))
        Text(
            text = stringResource(R.string.plan_example),
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(top = 16.dp),
        )
    }
}

@Composable
internal fun LocationPage() {
    PageLayout(
        title = stringResource(R.string.location_title),
        text = stringResource(R.string.location_text),
    ) {
        Icon(
            imageVector = Icons.Outlined.LocationOn,
            contentDescription = null,
            // Lines the pin up with the text: the icon has empty space around it
            modifier = Modifier.size(160.dp).offset(x = (-24).dp),
        )
    }
}

/** The city the app opens with. */
@Composable
internal fun CityPage(state: CityUIState, onEvent: (CityUIEvent) -> Unit, onAskLocation: () -> Unit) {
    PageLayout(
        title = stringResource(R.string.city_title),
        text = stringResource(R.string.city_text),
    ) {
        CitySelection(state, onEvent, onAskLocation)
    }
}

/** Something big at the top, words below. Scrolls when the screen is small or the font is large. */
@Composable
private fun PageLayout(
    title: String,
    text: String,
    details: List<String> = emptyList(),
    footer: @Composable () -> Unit = {},
    hero: @Composable () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        hero()
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(top = 24.dp),
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 12.dp),
        )
        details.forEach {
            Text(
                text = it,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 12.dp),
            )
        }
        footer()
    }
}

@Composable
private fun BigTemperature(degrees: Int) {
    // Sized in dp: it is a picture here, and must fit the screen at any font size
    val size = with(LocalDensity.current) { 152.dp.toSp() }
    Text(
        text = stringResource(R.string.degrees, degrees),
        style = TextStyle(fontFamily = MaterialTheme.typography.displayLarge.fontFamily, fontSize = size),
        maxLines = 1,
        softWrap = false,
    )
}
