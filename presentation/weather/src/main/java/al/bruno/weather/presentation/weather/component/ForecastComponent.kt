package al.bruno.weather.presentation.weather.component

import al.bruno.weather.presentation.ui.scrollEdgeBlur
import al.bruno.weather.presentation.weather.preview.PreviewData
import al.bruno.weather.presentation.ui.preview.WeatherPreviewTheme
import androidx.compose.ui.tooling.preview.PreviewLightDark
import al.bruno.weather.presentation.weather.R
import al.bruno.weather.presentation.model.ForecastUiModel
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp

/** The next days in three-hour steps, in the city's local time. */
@Composable
internal fun ForecastComponent(
    modifier: Modifier = Modifier,
    forecastUiModel: ForecastUiModel
) {
    Column(modifier = modifier.fillMaxWidth()) {
        HorizontalDivider()
        SectionLabel(
            text = stringResource(R.string.forecast),
            modifier = Modifier.padding(vertical = 12.dp)
        )
        val listState = rememberLazyListState()
        LazyRow(
            state = listState,
            modifier = Modifier.scrollEdgeBlur(listState),
            horizontalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            items(
                items = forecastUiModel.weather,
                key = { it.dtTxt },
            ) { weatherUiModel ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = weatherUiModel.dt.toCityTime(forecastUiModel.city.timezone),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    WeatherIcon(weatherUiModel.weather.first(), Modifier.size(56.dp))
                    Text(
                        text = weatherUiModel.main.temp.toDegrees(),
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun ForecastComponentPreview() {
    WeatherPreviewTheme {
        ForecastComponent(forecastUiModel = PreviewData.forecast)
    }
}
