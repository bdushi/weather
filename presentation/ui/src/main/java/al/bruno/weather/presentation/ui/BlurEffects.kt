package al.bruno.weather.presentation.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.ScrollableState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.blur.BlurRadiusSpec
import androidx.compose.ui.graphics.blur.BlurStop
import androidx.compose.ui.unit.dp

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

/** Slowly blurs in and out, for placeholders shown when there is no content yet. */
@Composable
fun Modifier.breathingBlur(): Modifier {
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
        blurRadiusSpec = BlurRadiusSpec.uniform(4.dp + 10.dp * amount)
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

private val EdgeBlurRadius = 12.dp
