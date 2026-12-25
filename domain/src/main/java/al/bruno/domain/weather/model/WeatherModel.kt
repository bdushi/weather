package al.bruno.domain.weather.model

/**
 * The weather services whose forecast can be shown. Each calculates its own, so values of two of them are never mixed.
 *
 * - [ICON]: Has no visibility.
 * - [DEFAULT]: Used until the user chooses.
 * - [of]: The default when there is no model with [code].
 *
 * @property code Its name on our server, from the list in `server/src/openMeteo.js`. Also stored, so it must not change.
 */
enum class WeatherModel(val code: String) {
    ECMWF("ecmwf"),
    GFS("gfs"),
    ICON("icon"),
    MET_OFFICE("met_office");

    companion object {
        val DEFAULT = ECMWF

        fun of(code: String?): WeatherModel = entries.find { it.code == code } ?: DEFAULT
    }
}
