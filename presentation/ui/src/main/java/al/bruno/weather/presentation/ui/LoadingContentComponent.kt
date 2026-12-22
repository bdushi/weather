package al.bruno.weather.presentation.ui

import al.bruno.weather.presentation.ui.preview.WeatherPreviewTheme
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
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp

/**
 * Shimmering placeholder in the shape of the loaded weather screen.
 *
 * @param text not drawn; read out by screen readers.
 */
@Composable
fun LoadingContentComponent(
    text: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .progressSemantics()
            .semantics { contentDescription = text }
            .padding(12.dp)
    ) {
        // Search bar
        Box(
            Modifier
                .padding(vertical = 8.dp)
                .fillMaxWidth()
                .height(56.dp)
                .shimmer(RoundedCornerShape(8.dp))
        )
        // Current weather
        Row(
            modifier = Modifier
                .padding(top = 12.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(Modifier.size(width = 150.dp, height = 24.dp).shimmer())
                Row(horizontalArrangement = Arrangement.spacedBy(32.dp)) {
                    Box(Modifier.size(72.dp).shimmer())
                    Box(Modifier.size(72.dp).shimmer())
                }
                Box(Modifier.size(width = 150.dp, height = 16.dp).shimmer())
            }
            Spacer(Modifier.weight(1f))
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(Modifier.size(width = 64.dp, height = 24.dp).shimmer())
                Box(Modifier.size(width = 112.dp, height = 16.dp).shimmer())
            }
        }
        // Forecast
        Box(
            Modifier
                .padding(top = 24.dp, bottom = 12.dp)
                .size(width = 110.dp, height = 24.dp)
                .shimmer()
        )
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            repeat(4) {
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(Modifier.size(width = 32.dp, height = 16.dp).shimmer())
                    Box(Modifier.fillMaxWidth().aspectRatio(1f).shimmer())
                    Box(Modifier.size(width = 48.dp, height = 16.dp).shimmer())
                }
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun LoadingContentComponentPreview() {
    WeatherPreviewTheme {
        LoadingContentComponent(text = "Loading")
    }
}
