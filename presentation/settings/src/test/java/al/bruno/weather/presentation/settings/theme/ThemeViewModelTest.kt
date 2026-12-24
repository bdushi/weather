package al.bruno.weather.presentation.settings.theme

import al.bruno.domain.weather.theme.AppTheme
import al.bruno.domain.weather.theme.ThemeProvider
import al.bruno.weather.core.analytics.InMemoryAnalyticsHistory
import al.bruno.weather.core.analytics.LoggingAnalyticsService
import al.bruno.weather.core.analytics.buildAnalytics
import al.bruno.weather.core.logging.Logging
import org.junit.Assert.assertEquals
import org.junit.Test

class ThemeViewModelTest {

    private class FakeThemes : ThemeProvider {
        var saved: AppTheme? = null
        override fun selected() = saved
        override fun select(theme: AppTheme?) { saved = theme }
        override fun restore() = Unit
    }

    @Test
    fun `sends each change once`() {
        val history = InMemoryAnalyticsHistory()
        val analytics = buildAnalytics { service(LoggingAnalyticsService(Logging.NONE)); history(history) }
        val viewModel = ThemeViewModel(FakeThemes(), analytics)

        viewModel.select(AppTheme.DARK)
        viewModel.select(AppTheme.DARK)
        viewModel.select(null)

        val sent = history.events().reversed().map { it.name to it.properties }
        assertEquals(listOf("dark", "phone").map { "theme_changed" to mapOf("theme" to it) }, sent)
    }
}
