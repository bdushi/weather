package al.bruno.domain.weather.model

/**
 * The weather services whose forecast can be shown. Each calculates its own, so values of two of them are never mixed.
 *
 * - [ICON]: Has no visibility.
 * - [DEFAULT]: Used until the user chooses.
 * - [of]: The default when there is no model with [code].
 *
 * @property code The name at Open-Meteo, also stored and sent to the assistant's server.
 */
enum class WeatherModel(val code: String) {
    ECMWF("ecmwf_ifs"),
    GFS("gfs_seamless"),
    ICON("icon_seamless"),
    MET_OFFICE("ukmo_seamless");

    companion object {
        val DEFAULT = ECMWF

        fun of(code: String?): WeatherModel = entries.find { it.code == code } ?: DEFAULT
    }
}
