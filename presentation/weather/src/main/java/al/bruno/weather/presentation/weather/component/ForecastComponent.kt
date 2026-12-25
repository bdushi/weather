package al.bruno.weather.presentation.weather.component

import al.bruno.domain.weather.model.WeatherModel
import al.bruno.weather.presentation.ui.preview.WeatherPreviewTheme
import al.bruno.weather.presentation.weather.R
import al.bruno.weather.presentation.weather.preview.PreviewData
import al.bruno.weather.presentation.weathermodel.R as ModelR
import al.bruno.weather.presentation.weathermodel.label
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.snapping.SnapPosition
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch

/** Grows with the font size, so the time always fits. */
internal val stepWidth: Dp
    @Composable get() = 56.dp * with(LocalDensity.current) { 14.sp.toDp() / 14.dp }.coerceAtLeast(1f)

/** Index of the step at the start of the row: the one the rest of the screen shows. */
internal val LazyListState.selectedStep: Int
    get() {
        val first = layoutInfo.visibleItemsInfo.firstOrNull { it.index == firstVisibleItemIndex }
        val pastHalf = first != null && firstVisibleItemScrollOffset > first.size / 2
        return firstVisibleItemIndex + if (pastHalf) 1 else 0
    }

/**
 * Now and the next days in three-hour steps. Works like a dial: scrolling moves through time, and
 * the step at the start of the row is the selected one (see [selectedStep]).
 *
 * @param weatherModel Where the forecast comes from. Not shown while it is unknown.
 */
@Composable
internal fun ForecastComponent(
    moments: List<WeatherMoment>,
    listState: LazyListState,
    weatherModel: WeatherModel?,
    onOpenModel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current
    LaunchedEffect(listState) {
        snapshotFlow { listState.selectedStep }.drop(1).collect {
            haptics.performHapticFeedback(HapticFeedbackType.SegmentFrequentTick)
        }
    }
    val selected = listState.selectedStep
    Column(modifier = modifier.fillMaxWidth()) {
        HorizontalDivider()
        Row(modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp), verticalAlignment = Alignment.CenterVertically) {
            SectionLabel(stringResource(R.string.forecast), Modifier.weight(1f))
            if (weatherModel != null) ModelButton(weatherModel, onOpenModel)
        }
        val stepWidth = stepWidth
        BoxWithConstraints {
            LazyRow(
                state = listState,
                flingBehavior = rememberSnapFlingBehavior(listState, SnapPosition.Start),
                // Room for the last step to reach the start of the row
                contentPadding = PaddingValues(end = (maxWidth - stepWidth).coerceAtLeast(0.dp)),
                horizontalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                itemsIndexed(moments) { index, moment ->
                    val alpha by animateFloatAsState(if (index == selected) 1f else 0.45f, label = "step")
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .width(stepWidth)
                            .graphicsLayer { this.alpha = alpha }
                            .clickable { scope.launch { listState.animateScrollToItem(index) } }
                            .semantics { this.selected = index == selected }
                    ) {
                        Text(
                            text = moment.time?.substringAfterLast(' ') ?: stringResource(R.string.now),
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 1
                        )
                        WeatherIcon(moment.condition, Modifier.size(56.dp))
                        Text(
                            text = moment.main.temp.toDegrees(),
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }
            }
        }
    }
}

/** The model with a small arrow, in the style of the heading beside it. */
@Composable
private fun ModelButton(model: WeatherModel, onClick: () -> Unit) {
    val title = stringResource(ModelR.string.weather_model)
    Row(
        modifier = Modifier
            .heightIn(min = 48.dp)
            .clickable(onClickLabel = title, role = Role.DropdownList, onClick = onClick),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(text = stringResource(model.label), style = MaterialTheme.typography.labelLarge)
        Icon(Icons.Outlined.KeyboardArrowDown, contentDescription = null, modifier = Modifier.size(20.dp))
    }
}

@PreviewLightDark
@Composable
private fun ForecastComponentPreview() {
    WeatherPreviewTheme {
        ForecastComponent(
            moments = moments(PreviewData.weather, PreviewData.forecast, LocalConfiguration.current.locales[0]),
            listState = rememberLazyListState(),
            weatherModel = WeatherModel.ECMWF,
            onOpenModel = {},
        )
    }
}
