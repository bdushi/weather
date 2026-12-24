package al.bruno.domain.weather.repository

import al.bruno.domain.weather.model.CitySuggestion

/** Cities whose name starts with [text], best match first. Throws when they can't be loaded. */
interface CitySuggestionRepository {
    suspend fun suggestions(text: String): List<CitySuggestion>
}
