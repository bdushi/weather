package al.bruno.weather.presentation.weather

import al.bruno.weather.core.viewmodel.Next
import al.bruno.weather.core.viewmodel.Reducer
import al.bruno.weather.presentation.model.LoadState

private typealias WeatherNext = Next<WeatherUIState, WeatherUIEffect, WeatherCommand>

/** The weather screen's complete behavior. Pure: no I/O, no coroutines. */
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
                    WeatherCommand.ResolveStart(id),
                ),
            )
        }

        is WeatherUIEvent.Search -> {
            val query = event.query.trim()
            when (val error = validate(query)) {
                null -> state.startFetch(query, save = true)
                else -> Next(state, effects = listOf(WeatherUIEffect.ShowError(error)))
            }
        }

        is WeatherUIEvent.OnSelectedItems -> state.startFetch(event.query, save = false)
        WeatherUIEvent.OnRetry ->
            if (state.target == null) state.restart(LoadState.Loading)
            else state.refetch(state.target)

        // The location may have been turned on, or "My location" picked again, in the meantime
        WeatherUIEvent.OnResumed ->
            if (state.loadState == LoadState.NoLocation) state.restart(LoadState.NoLocation)
            else Next(state)

        // The weather descriptions come translated from the server
        is WeatherUIEvent.OnLanguageShown -> {
            val shown = state.copy(language = event.language)
            if (state.language == null || state.language == event.language || state.target == null) Next(shown)
            else shown.refetch(state.target)
        }

        WeatherUIEvent.OnToggleTemperatureStyle -> {
            val large = !state.largeTemperature
            Next(state.copy(largeTemperature = large), commands = listOf(WeatherCommand.SaveTemperatureStyle(large)))
        }

        is WeatherUIEvent.OnDeleteCacheSearch -> {
            // Optimistic: remove now; DeleteFailed puts it back.
            val remaining = state.cacheSearch.filterNot { it.id == event.item.id }
            Next(
                state = state.copy(cacheSearch = remaining),
                effects = if (remaining.isEmpty()) listOf(WeatherUIEffect.ShowToast(WeatherMessage.HISTORY_CLEARED)) else emptyList(),
                commands = listOf(WeatherCommand.DeleteQuery(event.item)),
            )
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

        is WeatherUIEvent.DefaultCityResolved ->
            if (event.requestId != state.requestId) Next(state)
            else WeatherTarget.City(event.city).let { target ->
                Next(
                    state = state.copy(query = event.city, loadState = LoadState.Loading, target = target),
                    commands = listOf(WeatherCommand.FetchWeather(event.requestId, target)),
                )
            }

        is WeatherUIEvent.LocationUnavailable ->
            if (event.requestId != state.requestId) Next(state)
            else Next(
                state = state.copy(loadState = LoadState.NoLocation),
                // Only the first time: going back without a choice must not open it again
                effects = if (state.loadState == LoadState.NoLocation) emptyList() else listOf(WeatherUIEffect.ChooseCity),
            )

        is WeatherUIEvent.WeatherLoaded ->
            if (event.requestId != state.requestId) Next(state)                       // stale -> ignore
            else Next(
                state = state.copy(
                    loadState = LoadState.Success,
                    query = event.cityName,
                    weatherUiModel = event.weather,
                    forecastUiModel = event.forecast,
                    pendingSave = null,
                ),
                commands = listOfNotNull(state.pendingSave?.let(WeatherCommand::SaveQuery)),
            )

        is WeatherUIEvent.WeatherFailed ->
            if (event.requestId != state.requestId) Next(state)
            else Next(state.copy(loadState = LoadState.Error(event.message, event.isNotFound), pendingSave = null))

        is WeatherUIEvent.TemperatureStyleChanged -> Next(state.copy(largeTemperature = event.large))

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

    /** Finds out again where to start, showing [loadState] meanwhile; any in-flight fetch becomes stale. */
    private fun WeatherUIState.restart(loadState: LoadState): WeatherNext {
        val id = requestId + 1
        return Next(
            state = copy(requestId = id, loadState = loadState, pendingSave = null, target = null),
            commands = listOf(WeatherCommand.ResolveStart(id)),
        )
    }

    /** Starts a new fetch by city name; any in-flight fetch becomes stale. */
    private fun WeatherUIState.startFetch(query: String, save: Boolean): WeatherNext {
        val id = requestId + 1
        val target = WeatherTarget.City(query)
        return Next(
            state = copy(
                requestId = id,
                query = query,
                loadState = LoadState.Loading,
                pendingSave = if (save) query else null,
                target = target,
            ),
            commands = listOf(WeatherCommand.FetchWeather(id, target)),
        )
    }

    /** Fetches the same place again; any in-flight fetch becomes stale. */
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
