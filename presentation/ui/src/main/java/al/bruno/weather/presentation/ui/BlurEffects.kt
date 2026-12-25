package al.bruno.weather.presentation.ui

import android.os.Build
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.ScrollableState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.backdropBlur
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.blur.BlurRadiusSpec
import androidx.compose.ui.graphics.blur.BlurStop
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp

// Android 12+ draws the uniform blurs and Android 13+ the edge blur. Older versions skip the blur
// but still apply the alpha, so loading always looks different from loaded.

/** Blurs and fades old content while [loading], then brings it back into focus. */
@Composable
fun Modifier.loadingBlur(loading: Boolean): Modifier {
    val amount by animateFloatAsState(
        targetValue = if (loading) 1f else 0f,
        animationSpec = tween(durationMillis = 350),
        label = "loadingBlur",
    )
    return blur {
        if (amount > 0f) blurRadiusSpec = BlurRadiusSpec.uniform(16.dp * amount)
        edgeTreatment = BlurredEdgeTreatment.Unbounded
        alpha = 1f - 0.4f * amount
    }
}

/**
 * Slowly blurs in and out, for placeholders shown when there is no content yet, and for old content about to change.
 *
 * @param radius how strong the blur gets; less for small content.
 */
@Composable
fun Modifier.breathingBlur(radius: Dp = 14.dp): Modifier {
    val amount by rememberInfiniteTransition(label = "breathingBlur").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "breathingBlurAmount",
    )
    return blur {
        blurRadiusSpec = BlurRadiusSpec.uniform(lerp(radius * 0.3f, radius, amount))
        edgeTreatment = BlurredEdgeTreatment.Unbounded
        alpha = 1f - 0.5f * amount
    }
}

/** Blurs the right edge of a row while there is more to scroll to. */
fun Modifier.scrollEndBlur(state: ScrollableState): Modifier = blur {
    blurRadiusSpec = BlurRadiusSpec.horizontalGradient(
        listOf(
            BlurStop(fraction = 0f, radius = 0.dp),
            BlurStop(fraction = 0.88f, radius = 0.dp),
            BlurStop(fraction = 1f, radius = if (state.canScrollForward) EdgeBlurRadius else 0.dp),
        )
    )
}

/** Blurs the top and bottom edges of a column, each while there is more to scroll to on that side. */
fun Modifier.scrollEdgesBlur(state: ScrollableState): Modifier = blur {
    blurRadiusSpec = BlurRadiusSpec.verticalGradient(
        listOf(
            BlurStop(fraction = 0f, radius = if (state.canScrollBackward) EdgeBlurRadius else 0.dp),
            BlurStop(fraction = 0.1f, radius = 0.dp),
            BlurStop(fraction = 0.9f, radius = 0.dp),
            BlurStop(fraction = 1f, radius = if (state.canScrollForward) EdgeBlurRadius else 0.dp),
        )
    )
}

/**
 * Frosted glass in [shape]: blurs whatever is drawn behind it. Before Android 12 there is no blur, so
 * the color is almost solid there to keep the content readable.
 *
 * @param tint how much the glass color covers the blur, 0..1.
 */
@Composable
fun Modifier.glass(shape: Shape, tint: Float = 0.6f, outlined: Boolean = true): Modifier {
    val canBlur = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val glass = backdropBlur(GlassBlurRadius, BlurredEdgeTreatment(shape))
        .background(MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = if (canBlur) tint else 0.95f), shape)
    return if (outlined) glass.border(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f), shape) else glass
}

private val GlassBlurRadius = 16.dp
private val EdgeBlurRadius = 12.dp
