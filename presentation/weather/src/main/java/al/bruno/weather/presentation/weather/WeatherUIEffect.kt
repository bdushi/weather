package al.bruno.weather.presentation.weather

import al.bruno.weather.core.viewmodel.UIEffect
import androidx.annotation.StringRes

/**
 * What the weather screen does once.
 *
 * - [ChooseCity]: Opens the city selection, as there is no place to show the weather of.
 */
sealed interface WeatherUIEffect : UIEffect {
    data class ShowToast(val message: WeatherMessage) : WeatherUIEffect
    data class ShowError(val message: WeatherMessage) : WeatherUIEffect
    data object ChooseCity : WeatherUIEffect
}

/** Short messages, translated when they are shown. */
enum class WeatherMessage(@StringRes val text: Int) {
    EMPTY_SEARCH(R.string.search_empty),
    SHORT_SEARCH(R.string.search_too_short),
    HISTORY_CLEARED(R.string.history_cleared),
    HISTORY_FAILED(R.string.history_failed),
    DELETE_FAILED(R.string.delete_failed),
}
