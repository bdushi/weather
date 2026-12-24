package al.bruno.domain.weather.theme

/**
 * The theme of the app.
 *
 * - [selected]: The theme chosen for this app, or null when it follows the phone.
 * - [select]: Null follows the phone. Call on the main thread: open screens are recreated in the new theme.
 * - [restore]: Applies the chosen theme again. Call when the app starts, before the first screen.
 */
interface ThemeProvider {
    fun selected(): AppTheme?

    fun select(theme: AppTheme?)

    fun restore()
}
