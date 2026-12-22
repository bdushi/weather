package al.bruno.weather.presentation.ui

import al.bruno.weather.presentation.ui.preview.WeatherPreviewTheme
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun ErrorContentComponent(
    onRetry: () -> Unit,
    errorMessages: String,
    errorButton: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = errorMessages,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error
            )
            Spacer(modifier = Modifier.height(16.dp))
            TextButton(onClick = onRetry) {
                Text(
                    text = errorButton,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun ErrorContentComponentPreview() {
    WeatherPreviewTheme {
        ErrorContentComponent(onRetry = {}, errorMessages = "No internet connection", errorButton = "Re-Try", modifier = Modifier.height(200.dp))
    }
}
