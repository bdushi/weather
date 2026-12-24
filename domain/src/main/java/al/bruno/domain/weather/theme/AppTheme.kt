package al.bruno.domain.weather.theme

/**
 * The themes the app can be fixed to.
 *
 * - [of]: Null when there is no theme with [code].
 *
 * @property code The stored name, which must not change between versions.
 */
enum class AppTheme(
    val code: String,
) {
    LIGHT("light"),
    DARK("dark");

    companion object {
        fun of(code: String): AppTheme? = entries.find { it.code == code }
    }
}
