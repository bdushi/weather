package al.bruno.weather.presentation.settings.model

import al.bruno.domain.weather.model.WeatherModel
import al.bruno.weather.presentation.settings.R
import al.bruno.weather.presentation.settings.SelectionCards
import al.bruno.weather.presentation.settings.SelectionSheet
import al.bruno.weather.presentation.ui.preview.WeatherPreviewTheme
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp

@get:StringRes
internal val WeatherModel.label: Int
    get() = when (this) {
        WeatherModel.ECMWF -> R.string.model_ecmwf
        WeatherModel.GFS -> R.string.model_gfs
        WeatherModel.ICON -> R.string.model_icon
        WeatherModel.MET_OFFICE -> R.string.model_met_office
    }

/** The choice of the weather service. */
@Composable
internal fun WeatherModelSheet(
    selected: WeatherModel,
    onSelect: (WeatherModel) -> Unit,
    onDismiss: () -> Unit,
) {
    SelectionSheet(
        title = stringResource(R.string.weather_model),
        text = stringResource(R.string.weather_model_text),
        options = WeatherModel.entries,
        selected = selected,
        label = { stringResource(it.label) },
        onSelect = onSelect,
        onDismiss = onDismiss,
    )
}

@PreviewLightDark
@Composable
private fun WeatherModelCardsPreview() {
    WeatherPreviewTheme {
        Box(Modifier.background(MaterialTheme.colorScheme.scrim.copy(alpha = 0.32f)).padding(top = 16.dp)) {
            SelectionCards(
                title = stringResource(R.string.weather_model),
                text = stringResource(R.string.weather_model_text),
                options = WeatherModel.entries,
                selected = WeatherModel.ECMWF,
                label = { stringResource(it.label) },
                onSelect = {},
                onCancel = {},
            )
        }
    }
}
