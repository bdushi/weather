package al.bruno.domain.weather.language

/**
 * The language of the app. It is stored by the system, not with the app's other settings.
 *
 * - [selected]: The language chosen for this app, or null when it follows the phone.
 * - [current]: The language the app is shown in: the chosen one, or the best match for the phone.
 * - [select]: Null follows the phone. Call on the main thread: open screens are recreated in the new language.
 */
interface LanguageProvider {
    fun selected(): AppLanguage?

    fun current(): AppLanguage

    fun select(language: AppLanguage?)
}
