package al.bruno.weather.data.repository

import al.bruno.domain.weather.model.CitySuggestion
import al.bruno.domain.weather.repository.CitySuggestionRepository
import al.bruno.weather.data.network.CitySuggestionNetworkDataSource
import al.bruno.weather.data.repository.mapper.toCitySuggestion
import org.koin.core.annotation.Single

/** Keeps only cities, towns and villages, each once, so it asks for more places than it returns. */
@Single(createdAtStart = false, binds = [CitySuggestionRepository::class])
class CitySuggestionRepositoryImpl(
    private val citySuggestionNetworkDataSource: CitySuggestionNetworkDataSource
) : CitySuggestionRepository {
    override suspend fun suggestions(text: String): List<CitySuggestion> =
        citySuggestionNetworkDataSource
            .suggestions(text, count = 2 * MAX_SUGGESTIONS)
            .results
            .filter { it.featureCode?.startsWith("PPL") == true }
            .map { it.toCitySuggestion() }
            .distinctBy { it.name to it.region }
            .take(MAX_SUGGESTIONS)

    private companion object {
        const val MAX_SUGGESTIONS = 5
    }
}
