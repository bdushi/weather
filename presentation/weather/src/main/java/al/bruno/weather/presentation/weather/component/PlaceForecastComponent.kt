package al.bruno.weather.presentation.weather.component

import al.bruno.weather.presentation.model.ConditionUiModel
import al.bruno.weather.presentation.ui.preview.WeatherPreviewTheme
import al.bruno.weather.presentation.ui.scrollEndBlur
import al.bruno.weather.presentation.weather.R
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlin.math.roundToInt

/** The hours of each day of [forecast], in the style of the weather screen's forecast. Each day starts at sunrise. */
@Composable
internal fun PlaceForecastComponent(forecast: PlaceForecast, modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth().padding(top = 8.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        forecast.days.forEach { day -> DayComponent(forecast, day) }
    }
}

@Composable
private fun DayComponent(forecast: PlaceForecast, day: DayForecast) {
    val locale = LocalConfiguration.current.locales[0]
    val date = LocalDate.parse(day.date).format(DateTimeFormatter.ofPattern("EEE d MMM", locale))
    val firstOfDay = day.hours.indexOfFirst { it.time.substringBefore(':') >= day.sunrise.substringBefore(':') }
    val hours = rememberLazyListState(initialFirstVisibleItemIndex = firstOfDay.coerceAtLeast(0))
    Column(modifier = Modifier.fillMaxWidth()) {
        HorizontalDivider()
        SectionLabel(
            text = stringResource(R.string.place_day, forecast.place, forecast.elevation, date),
            modifier = Modifier.padding(vertical = 12.dp),
        )
        LazyRow(
            state = hours,
            modifier = Modifier.scrollEndBlur(hours),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(day.hours) { HourComponent(it) }
        }
        Row(modifier = Modifier.fillMaxWidth().padding(top = 12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            SunTime(stringResource(R.string.sunrise), day.sunrise)
            SunTime(stringResource(R.string.sunset), day.sunset)
        }
    }
}

@Composable
private fun HourComponent(hour: HourForecast) {
    val locale = LocalConfiguration.current.locales[0]
    val condition = conditionName(hour.condition)
    val unknown = stringResource(R.string.unknown_value)
    val wind = hour.wind?.let { stringResource(R.string.wind_speed, it.roundToInt()) } ?: unknown
    val visibility = hour.visibility?.let { stringResource(R.string.visibility_value, it.roundToInt().metersToKm(locale)) } ?: unknown
    val windLabel = stringResource(R.string.wind)
    val visibilityLabel = stringResource(R.string.visibility)
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier.width(stepWidth).semantics(mergeDescendants = true) {},
    ) {
        Text(text = hour.time, style = MaterialTheme.typography.bodyMedium, maxLines = 1)
        WeatherIcon(ConditionUiModel(id = 0, main = hour.condition, description = condition, icon = hour.icon), Modifier.size(48.dp))
        Text(text = hour.temperature.toDegrees(), style = MaterialTheme.typography.titleMedium)
        Detail(wind, windLabel)
        Detail(visibility, visibilityLabel)
    }
}

/** The unit shows what [value] is; screen readers also hear the [label]. */
@Composable
private fun Detail(value: String, label: String) {
    Text(
        text = value,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        modifier = Modifier.semantics { contentDescription = "$label $value" },
    )
}

@Composable
private fun SunTime(label: String, time: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.semantics(mergeDescendants = true) {}) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(text = time, style = MaterialTheme.typography.bodyMedium)
    }
}

@PreviewLightDark
@Composable
private fun PlaceForecastComponentPreview() {
    val hours = (6..18).map { HourForecast("%02d:00".format(it), "Clear", "01d", it - 14.0, 6.4, 24_000.0) }
    WeatherPreviewTheme {
        PlaceForecastComponent(PlaceForecast("Mount Korab", 2764, listOf(DayForecast("2026-12-27", "07:03", "16:10", hours))))
    }
}
