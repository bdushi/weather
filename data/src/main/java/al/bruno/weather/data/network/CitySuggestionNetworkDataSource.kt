package al.bruno.weather.data.network

import al.bruno.weather.data.network.model.CitySuggestionsResponse

/** Places whose name starts with [text], also countries and the like. */

interface CitySuggestionNetworkDataSource {
    suspend fun suggestions(text: String, count: Int): CitySuggestionsResponse
}
