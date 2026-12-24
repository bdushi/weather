package al.bruno.domain.weather.language

/**
 * The languages the app is translated into.
 *
 * - [of]: Null when the app isn't translated into [code].
 *
 * @property code Language code, also understood by the weather service.
 */
enum class AppLanguage(
    val code: String,
) {
    ALBANIAN("sq"),
    GERMAN("de"),
    ENGLISH("en"),
    SPANISH("es"),
    FRENCH("fr"),
    ITALIAN("it");

    companion object {
        fun of(code: String): AppLanguage? = entries.find { it.code == code }
    }
}
