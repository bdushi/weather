package al.bruno.domain.weather.usecase

import al.bruno.domain.weather.model.CitySuggestion
import al.bruno.domain.weather.repository.CitySuggestionRepository

/** Useful from [MIN_TEXT_LENGTH] letters: shorter texts are matched only with complete names. */
class GetCitySuggestionsUseCase(private val citySuggestionRepository: CitySuggestionRepository) {
    suspend operator fun invoke(text: String): List<CitySuggestion> =
        citySuggestionRepository.suggestions(text)

    companion object {
        const val MIN_TEXT_LENGTH = 3
    }
}
