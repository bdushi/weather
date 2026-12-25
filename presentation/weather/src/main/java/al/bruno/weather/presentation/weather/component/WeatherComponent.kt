package al.bruno.weather.presentation.weather.component

import al.bruno.weather.presentation.ui.preview.WeatherPreviewTheme
import al.bruno.weather.presentation.weather.R
import al.bruno.weather.presentation.weather.preview.PreviewData
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

/** The current weather, with either a very large or a compact temperature. */
@Composable
internal fun WeatherComponent(
    moment: WeatherMoment,
    largeTemperature: Boolean,
    onBackToNow: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Counts up or down to the new value while scrubbing through the forecast
    val temperature by animateIntAsState(moment.main.temp.roundToInt(), tween(300), label = "temperature")
    AnimatedContent(
        targetState = largeTemperature,
        label = "temperatureStyle",
        modifier = modifier.clickable(
            enabled = !moment.isNow,
            interactionSource = null,
            indication = null,
            onClickLabel = stringResource(R.string.back_to_now),
            onClick = onBackToNow
        )
    ) { large ->
        if (large) LargeWeather(moment, temperature) else CompactWeather(moment, temperature)
    }
}

/** Built around one very large temperature. */
@Composable
private fun LargeWeather(moment: WeatherMoment, temperature: Int) {
    val condition = moment.condition
    val main = moment.main
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                SectionLabel(moment.time ?: stringResource(R.string.now))
                Text(
                    text = condition.description.replaceFirstChar { it.uppercase() },
                    style = MaterialTheme.typography.titleLarge
                )
            }
            WeatherIcon(condition, Modifier.size(72.dp))
        }
        // Shrinks to stay on one line, e.g. for "-12°" or large system font sizes
        Text(
            text = "$temperature\u00B0",
            autoSize = TextAutoSize.StepBased(minFontSize = 56.sp, maxFontSize = 168.sp, stepSize = 4.sp),
            maxLines = 1,
            softWrap = false,
            style = MaterialTheme.typography.displayLarge.copy(
                fontWeight = FontWeight.Light,
                lineHeight = 1.1.em,
                letterSpacing = (-0.05).em
            ),
            modifier = Modifier.fillMaxWidth()
        )
        Text(
            text = stringResource(R.string.feels_like, main.feelsLike.toDegrees()),
            style = MaterialTheme.typography.bodyLarge
        )
        Text(
            text = stringResource(R.string.high_low, main.tempMax.toDegrees(), main.tempMin.toDegrees()),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/** [main] is the weather service's group of conditions, which it doesn't translate. */
@Composable
internal fun conditionName(main: String): String = when (main) {
    "Thunderstorm" -> stringResource(R.string.condition_thunderstorm)
    "Drizzle" -> stringResource(R.string.condition_drizzle)
    "Rain" -> stringResource(R.string.condition_rain)
    "Snow" -> stringResource(R.string.condition_snow)
    "Clear" -> stringResource(R.string.condition_clear)
    "Clouds" -> stringResource(R.string.condition_clouds)
    "Mist" -> stringResource(R.string.condition_mist)
    "Smoke" -> stringResource(R.string.condition_smoke)
    "Haze" -> stringResource(R.string.condition_haze)
    "Dust" -> stringResource(R.string.condition_dust)
    "Fog" -> stringResource(R.string.condition_fog)
    "Sand" -> stringResource(R.string.condition_sand)
    "Ash" -> stringResource(R.string.condition_ash)
    "Squall" -> stringResource(R.string.condition_squall)
    "Tornado" -> stringResource(R.string.condition_tornado)
    else -> main
}

/** The older style: a smaller temperature with the icon beside it. */
@Composable
private fun CompactWeather(moment: WeatherMoment, temperature: Int) {
    val condition = moment.condition
    val main = moment.main
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = moment.time ?: stringResource(R.string.weather_now),
                style = MaterialTheme.typography.titleLarge
            )
            Row(
                modifier = Modifier.padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "$temperature\u00B0",
                    maxLines = 1,
                    softWrap = false,
                    style = MaterialTheme.typography.displayLarge
                )
                WeatherIcon(condition, Modifier.size(72.dp))
            }
            Text(
                text = stringResource(R.string.high_low, main.tempMax.toDegrees(), main.tempMin.toDegrees()),
                style = MaterialTheme.typography.bodyMedium
            )
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = conditionName(condition.main),
                style = MaterialTheme.typography.titleLarge
            )
            Text(text = stringResource(R.string.feels_like, main.feelsLike.toDegrees()))
        }
    }
}

@PreviewLightDark
@Composable
private fun LargeWeatherPreview() {
    WeatherPreviewTheme {
        WeatherComponent(moment = PreviewData.weather.toMoment(), onBackToNow = {}, largeTemperature = true)
    }
}

@PreviewLightDark
@Composable
private fun LargeWeatherColdPreview() {
    WeatherPreviewTheme {
        WeatherComponent(moment = PreviewData.coldWeather.toMoment(), onBackToNow = {}, largeTemperature = true)
    }
}

@PreviewLightDark
@Composable
private fun CompactWeatherColdPreview() {
    WeatherPreviewTheme {
        WeatherComponent(moment = PreviewData.coldWeather.toMoment(), onBackToNow = {}, largeTemperature = false)
    }
}
