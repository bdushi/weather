package al.bruno.weather.presentation.weather.component

import al.bruno.weather.presentation.ui.breathingBlur
import al.bruno.weather.presentation.ui.preview.WeatherPreviewTheme
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
    modifier: Modifier = Modifier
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
                    .padding(top = 24.dp)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Placeholder(Modifier.size(width = 150.dp, height = 24.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(32.dp)) {
                        Placeholder(Modifier.size(72.dp))
                        Placeholder(Modifier.size(72.dp))
                    }
                    Placeholder(Modifier.size(width = 150.dp, height = 16.dp))
                }
                Spacer(Modifier.weight(1f))
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Placeholder(Modifier.size(width = 64.dp, height = 24.dp))
                    Placeholder(Modifier.size(width = 112.dp, height = 16.dp))
                }
            }
            // Forecast
            Placeholder(
                Modifier
                    .padding(top = 24.dp, bottom = 12.dp)
                    .size(width = 110.dp, height = 24.dp)
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                repeat(4) {
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Placeholder(Modifier.size(width = 32.dp, height = 16.dp))
                        Placeholder(Modifier.fillMaxWidth().aspectRatio(1f))
                        Placeholder(Modifier.size(width = 48.dp, height = 16.dp))
                    }
                }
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
