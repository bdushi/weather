package al.bruno.weather.core.language

import al.bruno.domain.weather.language.AppLanguage
import al.bruno.domain.weather.language.LanguageProvider
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import org.koin.core.annotation.Single
import java.util.Locale

/**
 * [LanguageProvider] on Android's per-app languages. From Android 13 the choice also shows in the
 * phone's settings; before that AppCompat stores it (see `autoStoreLocales` in the manifest).
 */
@Single(createdAtStart = false, binds = [LanguageProvider::class])
class AppCompatLanguageProvider : LanguageProvider {

    override fun selected(): AppLanguage? = AppCompatDelegate.getApplicationLocales().toList().firstSupported()

    override fun current(): AppLanguage =
        selected() ?: LocaleListCompat.getAdjustedDefault().toList().firstSupported() ?: AppLanguage.ENGLISH

    override fun select(language: AppLanguage?) = AppCompatDelegate.setApplicationLocales(
        if (language == null) LocaleListCompat.getEmptyLocaleList()
        else LocaleListCompat.forLanguageTags(language.code)
    )
}

private fun LocaleListCompat.toList(): List<Locale> = List(size()) { get(it) }.filterNotNull()

/** The first of the user's preferred languages that the app is translated into. */
internal fun List<Locale>.firstSupported(): AppLanguage? = firstNotNullOfOrNull { AppLanguage.of(it.language) }
