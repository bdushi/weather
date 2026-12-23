package al.bruno.weather.presentation.settings.language

import al.bruno.domain.weather.language.AppLanguage
import al.bruno.domain.weather.language.LanguageProvider
import al.bruno.weather.core.analytics.Analytics
import al.bruno.weather.core.analytics.invoke
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.koin.core.annotation.KoinViewModel

@KoinViewModel
class LanguageViewModel(
    private val languageProvider: LanguageProvider,
    private val analytics: Analytics,
) : ViewModel() {

    private val _selected = MutableStateFlow(languageProvider.selected())

    /** Null follows the phone's language. */
    val selected: StateFlow<AppLanguage?> = _selected.asStateFlow()

    /** The language can also be changed in the phone's settings. */
    fun refresh() {
        _selected.value = languageProvider.selected()
    }

    fun select(language: AppLanguage?) {
        if (language == _selected.value) return
        _selected.value = language
        analytics(LanguageChanged(language))
        languageProvider.select(language)
    }
}
