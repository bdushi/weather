package al.bruno.weather.presentation.weather.component

import al.bruno.weather.presentation.weather.R
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FormatSize
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource

/** Switches between the large and the compact temperature. */
@Composable
internal fun TemperatureStyleButton(largeTemperature: Boolean, onClick: () -> Unit) {
    IconButton(onClick = onClick) {
        Icon(
            imageVector = Icons.Outlined.FormatSize,
            contentDescription = stringResource(
                if (largeTemperature) R.string.show_compact_temperature else R.string.show_large_temperature
            )
        )
    }
}
