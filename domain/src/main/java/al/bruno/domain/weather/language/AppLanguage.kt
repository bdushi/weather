package al.bruno.domain.weather.language

/** The languages the app is translated into. */
enum class AppLanguage(
    /** Language code, also understood by the weather service. */
    val code: String,
) {
    ALBANIAN("sq"),
    GERMAN("de"),
    ENGLISH("en"),
    SPANISH("es"),
    FRENCH("fr"),
    ITALIAN("it");

    companion object {
        /** Null when the app isn't translated into [code]. */
        fun of(code: String): AppLanguage? = entries.find { it.code == code }
    }
}
