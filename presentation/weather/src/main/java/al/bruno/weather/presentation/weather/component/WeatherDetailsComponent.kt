package al.bruno.weather.presentation.weather.component

import al.bruno.weather.presentation.model.WeatherUiModel
import al.bruno.weather.presentation.ui.preview.WeatherPreviewTheme
import al.bruno.weather.presentation.weather.R
import al.bruno.weather.presentation.weather.preview.PreviewData
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

/**
 * Wind, humidity and other details at [moment], one per line. Visibility a weather model does not have shows as a
 * dash, so lines don't come and go while scrubbing.
 */
@Composable
internal fun WeatherDetailsComponent(
    weatherUiModel: WeatherUiModel,
    moment: WeatherMoment,
    modifier: Modifier = Modifier
) {
    val wind = moment.wind
    val locale = LocalConfiguration.current.locales[0]
    val windDirection = stringArrayResource(R.array.compass_points)[compassPoint(wind.deg)]
    val details = listOfNotNull(
        R.string.wind to stringResource(R.string.wind_value, wind.speed.roundToInt(), windDirection),
        R.string.humidity to stringResource(R.string.humidity_value, moment.main.humidity),
        R.string.pressure to stringResource(R.string.pressure_value, moment.main.pressure),
        R.string.visibility to (moment.visibility?.let { stringResource(R.string.visibility_value, it.metersToKm(locale)) }
            ?: stringResource(R.string.unknown_value)),
        weatherUiModel.sys.sunrise?.let { R.string.sunrise to it.toCityTime(weatherUiModel.timezone) },
        weatherUiModel.sys.sunset?.let { R.string.sunset to it.toCityTime(weatherUiModel.timezone) },
    )
    Column(modifier = modifier.fillMaxWidth()) {
        details.forEach { (label, value) ->
            HorizontalDivider()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics(mergeDescendants = true) {}
                    .padding(vertical = 12.dp)
            ) {
                Text(
                    text = stringResource(label),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                Text(text = value)
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun WeatherDetailsComponentPreview() {
    WeatherPreviewTheme {
        WeatherDetailsComponent(PreviewData.weather, PreviewData.weather.toMoment())
    }
}
