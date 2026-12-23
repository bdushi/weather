package al.bruno.domain.weather.language

/** The language of the app. It is stored by the system, not with the app's other settings. */
interface LanguageProvider {
    /** The language chosen for this app, or null when it follows the phone. */
    fun selected(): AppLanguage?

    /** The language the app is shown in: the chosen one, or the best match for the phone. */
    fun current(): AppLanguage

    /** Null follows the phone. Call on the main thread: open screens are recreated in the new language. */
    fun select(language: AppLanguage?)
}
