package al.bruno.weather.presentation.weather.component

import al.bruno.weather.presentation.model.ConditionUiModel
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.stringResource
import coil3.compose.AsyncImage

/** OpenWeather's color icon for [condition], drawn in shades of gray. */
@Composable
internal fun WeatherIcon(condition: ConditionUiModel, modifier: Modifier = Modifier) {
    val onLight = MaterialTheme.colorScheme.surface.luminance() > 0.5f
    AsyncImage(
        model = "https://openweathermap.org/img/wn/${condition.icon}@4x.png",
        contentDescription = stringResource(condition.sky.label),
        colorFilter = if (onLight) InvertedGrayscale else Grayscale,
        modifier = modifier,
    )
}

// OpenWeather draws front clouds in white and rain, rear clouds and moons in dark gray. Dark theme:
// keep the white and lift the dark gray, which is too faint on black.
private val Grayscale = grayscale(scale = 0.7f, offset = 77f)

// Light theme: swap light and dark, as white clouds vanish on white, and darken what becomes light gray
private val InvertedGrayscale = grayscale(scale = -0.7f, offset = 179f)

/** Removes color, then maps each brightness (0..255) to `brightness * scale + offset`. */
private fun grayscale(scale: Float, offset: Float) = ColorFilter.colorMatrix(
    ColorMatrix().apply {
        setToSaturation(0f)
        for (row in 0..2) {
            for (column in 0..2) this[row, column] *= scale
            this[row, 4] = offset
        }
    }
)
