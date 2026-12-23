package al.bruno.weather.presentation.weather.component

import al.bruno.presentation.ui.R
import al.bruno.weather.presentation.ui.glass
import al.bruno.weather.presentation.ui.preview.WeatherPreviewTheme
import al.bruno.weather.presentation.weather.R as WeatherR
import al.bruno.weather.presentation.weather.preview.PreviewData
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp

internal val BarHeight = 56.dp
internal val BarPadding = 8.dp

/** Space the bar covers at the top of the screen. */
internal val WeatherTopBarHeight = BarHeight + BarPadding * 2

/** Current city, temperature style and settings on glass, floating over the weather. A tap opens the search. */
@Composable
internal fun WeatherTopBar(
    city: String,
    largeTemperature: Boolean,
    onSearchClick: () -> Unit,
    onToggleTemperatureStyle: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .padding(horizontal = 12.dp, vertical = BarPadding)
            .fillMaxWidth()
            .height(BarHeight)
            .glass(CircleShape)
            .clip(CircleShape)
            .clickable(
                onClickLabel = stringResource(R.string.search),
                role = Role.Button,
                onClick = onSearchClick,
            )
            .padding(start = 16.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Outlined.LocationOn,
            contentDescription = null,
            modifier = Modifier.padding(end = 8.dp),
        )
        Text(
            text = city,
            style = MaterialTheme.typography.bodyLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        TemperatureStyleButton(largeTemperature = largeTemperature, onClick = onToggleTemperatureStyle)
        IconButton(onClick = onOpenSettings) {
            Icon(imageVector = Icons.Outlined.Settings, contentDescription = stringResource(WeatherR.string.settings))
        }
    }
}

@PreviewLightDark
@Composable
private fun WeatherTopBarPreview() {
    WeatherPreviewTheme {
        Box {
            // Something to blur
            WeatherDetailsComponent(PreviewData.weather, PreviewData.weather.toMoment())
            WeatherTopBar(
                city = "Tirana",
                largeTemperature = true,
                onSearchClick = {},
                onToggleTemperatureStyle = {},
                onOpenSettings = {},
            )
        }
    }
}
