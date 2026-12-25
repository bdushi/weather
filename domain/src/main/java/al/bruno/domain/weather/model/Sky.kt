package al.bruno.domain.weather.model

/** What the sky looks like. The server sends the same names, from the list in `server/src/openMeteo.js`. */
enum class Sky {
    CLEAR,
    MOSTLY_CLEAR,
    PARTLY_CLOUDY,
    OVERCAST,
    FOG,
    DRIZZLE,
    RAIN,
    SNOW,
    RAIN_SHOWERS,
    SNOW_SHOWERS,
    THUNDERSTORM,
}
