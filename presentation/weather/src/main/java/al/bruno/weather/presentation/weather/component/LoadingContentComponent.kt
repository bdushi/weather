package al.bruno.weather.presentation.weather.component

import al.bruno.weather.presentation.ui.breathingBlur
import al.bruno.weather.presentation.ui.preview.WeatherPreviewTheme
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.progressSemantics
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp

/**
 * Blurred placeholder in the shape of the loaded weather screen, for the first load only.
 *
 * @param text not drawn; read out by screen readers.
 */
@Composable
internal fun LoadingContentComponent(
    text: String,
    modifier: Modifier = Modifier,
    largeTemperature: Boolean = true
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .progressSemantics()
            .semantics { contentDescription = text }
            .breathingBlur()
    ) {
        // Search bar
        Placeholder(
            Modifier.padding(vertical = 8.dp).fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(8.dp)
        )
        Column(modifier = Modifier.padding(horizontal = 12.dp)) {
            // Current weather
            Row(
                modifier = Modifier
                    .padding(top = 20.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Placeholder(Modifier.size(width = 160.dp, height = 24.dp))
                Placeholder(Modifier.size(64.dp))
            }
            Placeholder(
                Modifier
                    .padding(vertical = if (largeTemperature) 24.dp else 8.dp)
                    .size(width = if (largeTemperature) 200.dp else 100.dp, height = if (largeTemperature) 136.dp else 56.dp)
            )
            Placeholder(Modifier.size(width = 130.dp, height = 18.dp))
            Placeholder(Modifier.padding(top = 8.dp).size(width = 160.dp, height = 18.dp))
            // Forecast
            Placeholder(Modifier.padding(top = 36.dp, bottom = 16.dp).size(width = 80.dp, height = 16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                repeat(5) {
                    Placeholder(Modifier.weight(1f).height(96.dp))
                }
            }
            // Details
            repeat(4) {
                Placeholder(Modifier.padding(top = 28.dp).fillMaxWidth().height(18.dp))
            }
        }
    }
}

@Composable
private fun Placeholder(modifier: Modifier, shape: Shape = MaterialTheme.shapes.small) {
    Box(modifier.background(MaterialTheme.colorScheme.surfaceContainerHighest, shape))
}

@PreviewLightDark
@Composable
private fun LoadingContentComponentPreview() {
    WeatherPreviewTheme {
        LoadingContentComponent(text = "Loading")
    }
}
