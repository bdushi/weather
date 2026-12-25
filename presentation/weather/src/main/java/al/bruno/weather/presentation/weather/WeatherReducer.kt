package al.bruno.weather.presentation.weather

import al.bruno.domain.weather.usecase.GetCitySuggestionsUseCase
import al.bruno.weather.core.viewmodel.Next
import al.bruno.weather.core.viewmodel.Reducer
import al.bruno.weather.presentation.model.CoordinatesUiModel
import al.bruno.weather.presentation.model.LoadState

private typealias WeatherNext = Next<WeatherUIState, WeatherUIEffect, WeatherCommand>

/**
 * The weather screen's complete behavior. Pure: no I/O, no coroutines.
 *
 * While typing, the old suggestions stay until the new ones are there, so the list doesn't flicker. A tapped
 * suggestion keeps its name, as the weather service can name a part of the city instead.
 *
 * - [track]: Also sends [event] to analytics. First, as the other commands can already lead to the next event.
 * - [restart]: Finds out again where to start, showing [loadState] meanwhile; any in-flight fetch becomes stale.
 * - [startFetch]: Starts a new fetch, which also closes the search; any in-flight fetch becomes stale.
 * - [refetch]: Fetches the same place again; any in-flight fetch becomes stale.
 */
object WeatherReducer : Reducer<WeatherUIState, WeatherUIEvent, WeatherUIEffect, WeatherCommand> {

    override fun reduce(state: WeatherUIState, event: WeatherUIEvent): WeatherNext = when (event) {

        WeatherUIEvent.Started -> {
            val id = state.requestId + 1
            Next(
                state = state.copy(requestId = id, loadState = LoadState.Loading, pendingSave = null),
                commands = listOf(
                    WeatherCommand.ObserveHistory,
                    WeatherCommand.ObserveSettings,
                    WeatherCommand.ObserveDefaultCity,
                    WeatherCommand.ObserveWeatherModel,
                    WeatherCommand.ResolveStart(id),
                ),
            )
        }

        is WeatherUIEvent.Search -> {
            val query = event.query.trim()
            when (val error = validate(query)) {
                null -> state.startFetch(WeatherTarget.City(query), query, save = true).track(WeatherAnalyticsEvent.CitySearched)
                else -> Next(state, effects = listOf(WeatherUIEffect.ShowError(error)))
            }
        }

        is WeatherUIEvent.OnSelectedItems -> state.startFetch(with(event.item) { target(query, region, coordinates) }, event.item.query, save = false)
            .track(WeatherAnalyticsEvent.RecentSearchOpened)

        is WeatherUIEvent.OnSearchTextChanged -> {
            val text = event.text.trim()
            when {
                text == state.searchText -> Next(state)
                text.length < GetCitySuggestionsUseCase.MIN_TEXT_LENGTH -> Next(state.withoutSuggestions().copy(searchText = text))
                else -> Next(
                    state = state.copy(searchText = text, isLoadingSuggestions = true),
                    commands = listOf(WeatherCommand.FetchSuggestions(text)),
                )
            }
        }

        is WeatherUIEvent.OnSuggestionSelected -> with(event.suggestion) {
            state.startFetch(WeatherTarget.Place(name, region, lat = coordinates.lat, lon = coordinates.lon), name, save = true)
                .track(WeatherAnalyticsEvent.CitySuggestionOpened)
        }

        // Back from a city that was not found to the weather that is still on screen
        WeatherUIEvent.OnSearchDismissed -> {
            val closed = state.withoutSuggestions()
            if (state.weatherUiModel == null || (state.loadState as? LoadState.Error)?.isNotFound != true) Next(closed)
            else Next(
                closed.copy(loadState = LoadState.Success, query = state.weatherUiModel.name, target = state.shownTarget)
            )
        }

        WeatherUIEvent.OnRetry ->
            (if (state.target == null) state.restart(LoadState.Loading) else state.refetch(state.target))
                .track(WeatherAnalyticsEvent.RetryTapped)

        // The location may have been turned on, or "My location" picked again, in the meantime
        WeatherUIEvent.OnResumed ->
            if (state.loadState == LoadState.NoLocation) state.restart(LoadState.NoLocation)
            else Next(state)

        // The city's name comes translated from the server
        is WeatherUIEvent.OnLanguageShown -> {
            val shown = state.copy(language = event.language)
            if (state.language == null || state.language == event.language || state.target == null) Next(shown)
            else shown.refetch(state.target)
        }

        WeatherUIEvent.OnToggleTemperatureStyle -> {
            val large = !state.largeTemperature
            val style = if (large) WeatherAnalyticsEvent.Style.LARGE else WeatherAnalyticsEvent.Style.COMPACT
            WeatherNext(state.copy(largeTemperature = large), commands = listOf(WeatherCommand.SaveTemperatureStyle(large)))
                .track(WeatherAnalyticsEvent.TemperatureStyleChanged(style))
        }

        is WeatherUIEvent.OnDeleteCacheSearch -> {
            // Optimistic: remove now; DeleteFailed puts it back.
            val remaining = state.cacheSearch.filterNot { it.id == event.item.id }
            WeatherNext(
                state = state.copy(cacheSearch = remaining),
                effects = if (remaining.isEmpty()) listOf(WeatherUIEffect.ShowToast(WeatherMessage.HISTORY_CLEARED)) else emptyList(),
                commands = listOf(WeatherCommand.DeleteQuery(event.item)),
            ).track(WeatherAnalyticsEvent.RecentSearchDeleted)
        }

        // ---- results ----

        is WeatherUIEvent.LocationResolved ->
            if (event.requestId != state.requestId) Next(state)                       // a newer fetch started
            else WeatherTarget.Coordinates(event.lat, event.lon).let { target ->
                Next(
                    state = state.copy(loadState = LoadState.Loading, target = target),
                    commands = listOf(WeatherCommand.FetchWeather(event.requestId, target)),
                )
            }

        // Show the new choice right away, as if the app had just opened
        WeatherUIEvent.DefaultCityChanged -> state.restart(LoadState.Loading)

        is WeatherUIEvent.WeatherModelChanged -> {
            val changed = state.copy(weatherModel = event.model)
            if (state.weatherModel == null || state.weatherModel == event.model || state.target == null) Next(changed)
            else changed.refetch(state.target)
        }

        is WeatherUIEvent.DefaultCityResolved ->
            if (event.requestId != state.requestId) Next(state)
            else target(event.city, region = "", event.coordinates).let { target ->
                Next(
                    state = state.copy(query = event.city, loadState = LoadState.Loading, target = target),
                    commands = listOf(WeatherCommand.FetchWeather(event.requestId, target)),
                )
            }

        is WeatherUIEvent.LocationUnavailable ->
            // Only the first time: going back without a choice must not open the city selection again
            if (event.requestId != state.requestId || state.loadState == LoadState.NoLocation) Next(state)
            else WeatherNext(
                state = state.copy(loadState = LoadState.NoLocation),
                effects = listOf(WeatherUIEffect.ChooseCity),
            ).track(WeatherAnalyticsEvent.LocationUnavailable)

        is WeatherUIEvent.WeatherLoaded ->
            if (event.requestId != state.requestId) Next(state)                       // stale -> ignore
            else {
                val place = state.target as? WeatherTarget.Place
                WeatherNext(
                    state = state.copy(
                        loadState = LoadState.Success,
                        query = place?.name ?: event.cityName,
                        weatherUiModel = if (place == null) event.weather else event.weather.copy(name = place.name),
                        forecastUiModel = event.forecast,
                        shownTarget = state.target,
                        pendingSave = null,
                    ),
                    commands = listOfNotNull(state.pendingSave?.let { WeatherCommand.SaveQuery(it, place) }),
                ).track(
                    WeatherAnalyticsEvent.WeatherLoaded(
                        if (state.target is WeatherTarget.Coordinates) WeatherAnalyticsEvent.Place.LOCATION
                        else WeatherAnalyticsEvent.Place.CITY
                    )
                )
            }

        is WeatherUIEvent.WeatherFailed ->
            if (event.requestId != state.requestId) Next(state)
            else WeatherNext(state.copy(loadState = LoadState.Error(event.message, event.isNotFound), pendingSave = null))
                .track(
                    WeatherAnalyticsEvent.WeatherFailed(
                        if (event.isNotFound) WeatherAnalyticsEvent.Reason.CITY_NOT_FOUND else WeatherAnalyticsEvent.Reason.OTHER
                    )
                )

        is WeatherUIEvent.TemperatureStyleChanged -> Next(state.copy(largeTemperature = event.large))

        is WeatherUIEvent.SuggestionsLoaded ->
            if (event.text != state.searchText) Next(state)
            else Next(state.copy(suggestions = event.suggestions, isLoadingSuggestions = false))

        is WeatherUIEvent.HistoryChanged -> Next(state.copy(cacheSearch = event.items))

        is WeatherUIEvent.HistoryFailed ->
            Next(state, effects = listOf(WeatherUIEffect.ShowError(WeatherMessage.HISTORY_FAILED)))

        is WeatherUIEvent.DeleteFailed -> Next(
            state = state.copy(
                cacheSearch = if (state.cacheSearch.any { it.id == event.item.id }) state.cacheSearch
                else state.cacheSearch + event.item,
            ),
            effects = listOf(WeatherUIEffect.ShowError(WeatherMessage.DELETE_FAILED)),
        )
    }

    private fun WeatherNext.track(event: WeatherAnalyticsEvent): WeatherNext =
        copy(commands = listOf(WeatherCommand.Track(event)) + commands)

    private fun WeatherUIState.restart(loadState: LoadState): WeatherNext {
        val id = requestId + 1
        return Next(
            state = copy(requestId = id, loadState = loadState, pendingSave = null, target = null),
            commands = listOf(WeatherCommand.ResolveStart(id)),
        )
    }

    private fun target(name: String, region: String, coordinates: CoordinatesUiModel?): WeatherTarget =
        if (coordinates == null) WeatherTarget.City(name)
        else WeatherTarget.Place(name, region, lat = coordinates.lat, lon = coordinates.lon)

    private fun WeatherUIState.withoutSuggestions() =
        copy(searchText = "", suggestions = emptyList(), isLoadingSuggestions = false)

    private fun WeatherUIState.startFetch(target: WeatherTarget, query: String, save: Boolean): WeatherNext {
        val id = requestId + 1
        return Next(
            state = withoutSuggestions().copy(
                requestId = id,
                query = query,
                loadState = LoadState.Loading,
                pendingSave = if (save) query else null,
                target = target,
            ),
            commands = listOf(WeatherCommand.FetchWeather(id, target)),
        )
    }

    private fun WeatherUIState.refetch(target: WeatherTarget): WeatherNext {
        val id = requestId + 1
        return Next(
            state = copy(requestId = id, loadState = LoadState.Loading),
            commands = listOf(WeatherCommand.FetchWeather(id, target)),
        )
    }
}

/** Returns the error for an invalid (already trimmed) query, or null if it's valid. */
internal fun validate(query: String): WeatherMessage? = when {
    query.isEmpty() -> WeatherMessage.EMPTY_SEARCH
    query.length < 2 -> WeatherMessage.SHORT_SEARCH
    else -> null
}
