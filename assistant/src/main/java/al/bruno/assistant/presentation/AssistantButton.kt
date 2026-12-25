package al.bruno.assistant.presentation

import al.bruno.assistant.R
import al.bruno.weather.presentation.ui.preview.WeatherPreviewTheme
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp

/** A star with four points. Not the logo of an AI company, which would not be ours to use. */
internal val Spark: ImageVector = ImageVector.Builder(
    name = "Spark",
    defaultWidth = 24.dp,
    defaultHeight = 24.dp,
    viewportWidth = 24f,
    viewportHeight = 24f,
).path(fill = SolidColor(Color.Black)) {
    moveTo(12f, 1.5f)
    curveTo(12.7f, 8f, 16f, 11.3f, 22.5f, 12f)
    curveTo(16f, 12.7f, 12.7f, 16f, 12f, 22.5f)
    curveTo(11.3f, 16f, 8f, 12.7f, 1.5f, 12f)
    curveTo(8f, 11.3f, 11.3f, 8f, 12f, 1.5f)
    close()
}.build()

/** Opens the assistant. The spark turns and swells now and then, and rests in between. */
@Composable
fun AssistantButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    val turn by rememberInfiniteTransition(label = "spark").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            keyframes {
                durationMillis = SPARK_CYCLE_MS
                0f at 0 using FastOutSlowInEasing
                1f at SPARK_TURN_MS using LinearEasing
                1f at SPARK_CYCLE_MS
            }
        ),
        label = "sparkTurn",
    )
    Box(
        modifier = modifier
            .size(ButtonSize)
            .clip(CircleShape)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Spark,
            contentDescription = stringResource(R.string.assistant_title),
            tint = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(28.dp).graphicsLayer {
                val swell = 1f + 0.8f * turn * (1f - turn)
                rotationZ = 180f * turn
                scaleX = swell
                scaleY = swell
            },
        )
    }
}

private val ButtonSize = 56.dp
private const val SPARK_TURN_MS = 1_600
private const val SPARK_CYCLE_MS = 5_000

@PreviewLightDark
@Composable
private fun AssistantButtonPreview() {
    WeatherPreviewTheme { AssistantButton(onClick = {}) }
}
