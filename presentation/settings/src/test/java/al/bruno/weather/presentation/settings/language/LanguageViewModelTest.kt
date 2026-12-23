package al.bruno.weather.presentation.settings.language

import al.bruno.domain.weather.language.AppLanguage
import al.bruno.domain.weather.language.LanguageProvider
import al.bruno.weather.core.analytics.InMemoryAnalyticsHistory
import al.bruno.weather.core.analytics.LoggingAnalyticsService
import al.bruno.weather.core.analytics.buildAnalytics
import al.bruno.weather.core.logging.Logging
import org.junit.Assert.assertEquals
import org.junit.Test

class LanguageViewModelTest {

    private class FakeLanguages : LanguageProvider {
        var saved: AppLanguage? = null
        override fun selected() = saved
        override fun current() = saved ?: AppLanguage.ENGLISH
        override fun select(language: AppLanguage?) { saved = language }
    }

    @Test
    fun `sends each change once`() {
        val history = InMemoryAnalyticsHistory()
        val analytics = buildAnalytics { service(LoggingAnalyticsService(Logging.NONE)); history(history) }
        val viewModel = LanguageViewModel(FakeLanguages(), analytics)

        viewModel.select(AppLanguage.ALBANIAN)
        viewModel.select(AppLanguage.ALBANIAN)
        viewModel.select(null)

        val sent = history.events().reversed().map { it.name to it.properties }
        assertEquals(listOf("sq", "phone").map { "language_changed" to mapOf("language" to it) }, sent)
    }
}
