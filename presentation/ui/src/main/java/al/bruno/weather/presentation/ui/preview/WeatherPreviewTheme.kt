package al.bruno.weather.presentation.ui.preview

import al.bruno.weather.presentation.ui.theme.WeatherTheme
import android.graphics.Color
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import coil3.ColorImage
import coil3.annotation.ExperimentalCoilApi
import coil3.compose.AsyncImagePreviewHandler
import coil3.compose.LocalAsyncImagePreviewHandler

/** Theme for `@Preview` functions: fixed colors, and a gray box in place of network images. */
@OptIn(ExperimentalCoilApi::class)
@Composable
fun WeatherPreviewTheme(content: @Composable () -> Unit) {
    val imageHandler = AsyncImagePreviewHandler { ColorImage(Color.LTGRAY, width = 200, height = 200) }
    CompositionLocalProvider(LocalAsyncImagePreviewHandler provides imageHandler) {
        WeatherTheme(dynamicColor = false) {
            Surface(content = content)
        }
    }
}
