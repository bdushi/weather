package al.bruno.weather.presentation.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

private val Black = Color(0xFF000000)
private val White = Color(0xFFFFFFFF)
private val Gray10 = Color(0xFF121212)
private val Gray15 = Color(0xFF1C1C1C)
private val Gray20 = Color(0xFF2A2A2A)
private val Gray25 = Color(0xFF383838)
private val Gray40 = Color(0xFF5C5C5C)
private val Gray50 = Color(0xFF757575)
private val Gray65 = Color(0xFF9E9E9E)
private val Gray75 = Color(0xFFBDBDBD)
private val Gray85 = Color(0xFFD9D9D9)
private val Gray90 = Color(0xFFE6E6E6)
private val Gray95 = Color(0xFFF0F0F0)
private val Gray98 = Color(0xFFF7F7F7)

// Every role is set, so none falls back to Material's default purple. Errors use the text color
// too: they stand out by their wording and position, not by red.

internal val LightColorScheme: ColorScheme = lightColorScheme(
    primary = Black,
    onPrimary = White,
    primaryContainer = Gray90,
    onPrimaryContainer = Black,
    inversePrimary = White,
    secondary = Gray40,
    onSecondary = White,
    secondaryContainer = Gray90,
    onSecondaryContainer = Black,
    tertiary = Gray40,
    onTertiary = White,
    tertiaryContainer = Gray90,
    onTertiaryContainer = Black,
    background = White,
    onBackground = Black,
    surface = White,
    onSurface = Black,
    surfaceVariant = Gray90,
    onSurfaceVariant = Gray40,
    surfaceTint = Black,
    inverseSurface = Gray15,
    inverseOnSurface = White,
    error = Black,
    onError = White,
    errorContainer = Gray90,
    onErrorContainer = Black,
    outline = Gray50,
    outlineVariant = Gray75,
    scrim = Black,
    surfaceBright = White,
    surfaceDim = Gray85,
    surfaceContainerLowest = White,
    surfaceContainerLow = Gray98,
    surfaceContainer = Gray95,
    surfaceContainerHigh = Gray95,
    surfaceContainerHighest = Gray90,
)

internal val DarkColorScheme: ColorScheme = darkColorScheme(
    primary = White,
    onPrimary = Black,
    primaryContainer = Gray25,
    onPrimaryContainer = White,
    inversePrimary = Black,
    secondary = Gray75,
    onSecondary = Black,
    secondaryContainer = Gray25,
    onSecondaryContainer = White,
    tertiary = Gray75,
    onTertiary = Black,
    tertiaryContainer = Gray25,
    onTertiaryContainer = White,
    background = Black,
    onBackground = White,
    surface = Black,
    onSurface = White,
    surfaceVariant = Gray25,
    onSurfaceVariant = Gray75,
    surfaceTint = White,
    inverseSurface = Gray90,
    inverseOnSurface = Black,
    error = White,
    onError = Black,
    errorContainer = Gray25,
    onErrorContainer = White,
    outline = Gray65,
    outlineVariant = Gray25,
    scrim = Black,
    surfaceBright = Gray25,
    surfaceDim = Black,
    surfaceContainerLowest = Black,
    surfaceContainerLow = Gray10,
    surfaceContainer = Gray15,
    surfaceContainerHigh = Gray15,
    surfaceContainerHighest = Gray20,
)
