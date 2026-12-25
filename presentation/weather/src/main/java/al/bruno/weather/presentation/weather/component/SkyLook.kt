package al.bruno.weather.presentation.weather.component

import al.bruno.domain.weather.model.Sky
import al.bruno.weather.presentation.model.ConditionUiModel
import al.bruno.weather.presentation.weather.R
import androidx.annotation.StringRes

/**
 * How a [Sky] is shown. Showers have the name of rain or snow.
 *
 * @property icon The number of OpenWeather's icon.
 */
private class SkyLook(@param:StringRes val label: Int, val icon: String)

private val Sky.look: SkyLook
    get() = when (this) {
        Sky.CLEAR -> SkyLook(R.string.condition_clear, "01")
        Sky.MOSTLY_CLEAR -> SkyLook(R.string.condition_mostly_clear, "02")
        Sky.PARTLY_CLOUDY -> SkyLook(R.string.condition_partly_cloudy, "03")
        Sky.OVERCAST -> SkyLook(R.string.condition_overcast, "04")
        Sky.FOG -> SkyLook(R.string.condition_fog, "50")
        Sky.DRIZZLE -> SkyLook(R.string.condition_drizzle, "09")
        Sky.RAIN -> SkyLook(R.string.condition_rain, "10")
        Sky.SNOW -> SkyLook(R.string.condition_snow, "13")
        Sky.RAIN_SHOWERS -> SkyLook(R.string.condition_rain, "09")
        Sky.SNOW_SHOWERS -> SkyLook(R.string.condition_snow, "13")
        Sky.THUNDERSTORM -> SkyLook(R.string.condition_thunderstorm, "11")
    }

@get:StringRes
internal val Sky.label: Int get() = look.label

/** The name of OpenWeather's icon, with a sun or a moon. */
internal val ConditionUiModel.icon: String get() = sky.look.icon + if (isDay) "d" else "n"
