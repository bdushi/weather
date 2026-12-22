package al.bruno.weather.presentation.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/** The one font of the app. Change it here to change it everywhere. */
private val AppFont = FontFamily.Monospace

private fun TextStyle.mono(weight: FontWeight? = fontWeight) =
    copy(fontFamily = AppFont, fontWeight = weight, letterSpacing = 0.sp)

/** Material's default sizes, all in [AppFont]. */
internal val Typography = Typography().run {
    copy(
        displayLarge = displayLarge.mono(),
        displayMedium = displayMedium.mono(),
        displaySmall = displaySmall.mono(),
        headlineLarge = headlineLarge.mono(),
        headlineMedium = headlineMedium.mono(),
        headlineSmall = headlineSmall.mono(),
        titleLarge = titleLarge.mono(FontWeight.SemiBold),
        titleMedium = titleMedium.mono(FontWeight.SemiBold),
        titleSmall = titleSmall.mono(),
        bodyLarge = bodyLarge.mono(),
        bodyMedium = bodyMedium.mono(),
        bodySmall = bodySmall.mono(),
        labelLarge = labelLarge.mono(),
        labelMedium = labelMedium.mono(),
        labelSmall = labelSmall.mono(),
    )
}
