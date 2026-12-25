package al.bruno.weather.presentation.weather

import al.bruno.domain.weather.model.WeatherModel
import al.bruno.weather.core.viewmodel.Next
import al.bruno.weather.presentation.model.CacheSearchUiModel
import al.bruno.weather.presentation.model.CitySuggestionUiModel
import al.bruno.weather.presentation.model.CoordinatesUiModel
import al.bruno.weather.presentation.model.ForecastUiModel
import al.bruno.weather.presentation.model.LoadState
import al.bruno.weather.presentation.model.WeatherUiModel
import io.mockk.mockk
import al.bruno.weather.presentation.weather.preview.PreviewData
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Plain JUnit: the reducer is pure, so no coroutines, Koin or fake use cases. Always assert the whole Next.
 *
 * - [next]: Typed Next, so assertEquals can infer the type arguments.
 */
class WeatherReducerTest {

    private val weather = mockk<WeatherUiModel>()
    private val forecast = mockk<ForecastUiModel>()
    private val paris = CacheSearchUiModel(id = 1, query = "Paris")
    private val rome = CacheSearchUiModel(id = 2, query = "Rome")

    private val loadedCity = WeatherCommand.Track(WeatherAnalyticsEvent.WeatherLoaded(WeatherAnalyticsEvent.Place.CITY))

    private fun reduce(state: WeatherUIState, event: WeatherUIEvent) = WeatherReducer.reduce(state, event)

    private fun next(
        state: WeatherUIState,
        effects: List<WeatherUIEffect> = emptyList(),
        commands: List<WeatherCommand> = emptyList(),
    ) = Next(state, effects, commands)

    // ---- start ----

    @Test
    fun `started observes history and finds out where to start`() {
        assertEquals(
            next(
                state = WeatherUIState(requestId = 1, loadState = LoadState.Loading),
                commands = listOf(
                    WeatherCommand.ObserveHistory,
                    WeatherCommand.ObserveSettings,
                    WeatherCommand.ObserveDefaultCity,
                    WeatherCommand.ObserveWeatherModel,
                    WeatherCommand.ResolveStart(requestId = 1),
                ),
            ),
            reduce(WeatherUIState(), WeatherUIEvent.Started),
        )
    }

    @Test
    fun `resolved location fetches weather by coordinates`() {
        val here = WeatherTarget.Coordinates(lat = 41.3, lon = 19.8)
        val state = WeatherUIState(requestId = 1)
        assertEquals(
            next(state.copy(target = here), commands = listOf(WeatherCommand.FetchWeather(1, here))),
            reduce(state, WeatherUIEvent.LocationResolved(requestId = 1, lat = 41.3, lon = 19.8)),
        )
    }

    @Test
    fun `a new default city replaces the weather on screen`() {
        val state = WeatherUIState(requestId = 3, query = "Oslo", loadState = LoadState.Success, target = WeatherTarget.City("Oslo"))
        assertEquals(
            next(
                state = state.copy(requestId = 4, loadState = LoadState.Loading, target = null),
                commands = listOf(WeatherCommand.ResolveStart(requestId = 4)),
            ),
            reduce(state, WeatherUIEvent.DefaultCityChanged),
        )
    }

    @Test
    fun `a default city is fetched by name, unless the user already searched`() {
        val state = WeatherUIState(requestId = 1)
        assertEquals(
            next(
                state = state.copy(query = "Tirana", target = WeatherTarget.City("Tirana")),
                commands = listOf(WeatherCommand.FetchWeather(1, WeatherTarget.City("Tirana"))),
            ),
            reduce(state, WeatherUIEvent.DefaultCityResolved(requestId = 1, city = "Tirana")),
        )
        val searched = WeatherUIState(requestId = 2, query = "Paris")
        assertEquals(next(searched), reduce(searched, WeatherUIEvent.DefaultCityResolved(requestId = 1, city = "Tirana")))
    }

    @Test
    fun `without a location the city selection opens, unless the user already searched`() {
        val state = WeatherUIState(requestId = 1)
        assertEquals(
            next(state.copy(loadState = LoadState.NoLocation), effects = listOf(WeatherUIEffect.ChooseCity), commands = listOf(WeatherCommand.Track(WeatherAnalyticsEvent.LocationUnavailable))),
            reduce(state, WeatherUIEvent.LocationUnavailable(requestId = 1)),
        )
        val searched = WeatherUIState(requestId = 2, query = "Paris")
        assertEquals(next(searched), reduce(searched, WeatherUIEvent.LocationUnavailable(requestId = 1)))
    }

    @Test
    fun `coming back without a location looks for it again, but does not open the city selection again`() {
        val noLocation = WeatherUIState(requestId = 1, loadState = LoadState.NoLocation)
        val retrying = noLocation.copy(requestId = 2)
        assertEquals(
            next(retrying, commands = listOf(WeatherCommand.ResolveStart(requestId = 2))),
            reduce(noLocation, WeatherUIEvent.OnResumed),
        )
        assertEquals(next(retrying), reduce(retrying, WeatherUIEvent.LocationUnavailable(requestId = 2)))

        val here = WeatherTarget.Coordinates(lat = 41.3, lon = 19.8)
        assertEquals(
            next(retrying.copy(loadState = LoadState.Loading, target = here), commands = listOf(WeatherCommand.FetchWeather(2, here))),
            reduce(retrying, WeatherUIEvent.LocationResolved(requestId = 2, lat = 41.3, lon = 19.8)),
        )
    }

    @Test
    fun `coming back to the weather changes nothing`() {
        for (loadState in listOf(LoadState.Loading, LoadState.Success, LoadState.Error("offline"))) {
            val state = WeatherUIState(requestId = 1, loadState = loadState)
            assertEquals(next(state), reduce(state, WeatherUIEvent.OnResumed))
        }
    }

    @Test
    fun `location resolved after the user already searched is ignored`() {
        val state = WeatherUIState(requestId = 2, query = "Paris")
        assertEquals(next(state), reduce(state, WeatherUIEvent.LocationResolved(requestId = 1, lat = 0.0, lon = 0.0)))
    }

    // ---- temperature style ----

    @Test
    fun `toggling the temperature style switches it and saves the choice`() {
        fun tracked(style: WeatherAnalyticsEvent.Style) = WeatherCommand.Track(WeatherAnalyticsEvent.TemperatureStyleChanged(style))
        val large = WeatherUIState(largeTemperature = true)
        val compact = WeatherUIState(largeTemperature = false)
        assertEquals(
            next(compact, commands = listOf(tracked(WeatherAnalyticsEvent.Style.COMPACT), WeatherCommand.SaveTemperatureStyle(large = false))),
            reduce(large, WeatherUIEvent.OnToggleTemperatureStyle),
        )
        assertEquals(
            next(large, commands = listOf(tracked(WeatherAnalyticsEvent.Style.LARGE), WeatherCommand.SaveTemperatureStyle(large = true))),
            reduce(compact, WeatherUIEvent.OnToggleTemperatureStyle),
        )
    }

    @Test
    fun `the saved temperature style is applied without saving it again`() {
        assertEquals(
            next(WeatherUIState(largeTemperature = false)),
            reduce(WeatherUIState(), WeatherUIEvent.TemperatureStyleChanged(large = false)),
        )
    }

    // ---- search ----

    @Test
    fun `valid search trims, starts a fetch and remembers to save`() {
        assertEquals(
            next(
                state = WeatherUIState(query = "Paris", loadState = LoadState.Loading, requestId = 1, pendingSave = "Paris", target = WeatherTarget.City("Paris")),
                commands = listOf(WeatherCommand.Track(WeatherAnalyticsEvent.CitySearched), WeatherCommand.FetchWeather(1, WeatherTarget.City("Paris"))),
            ),
            reduce(WeatherUIState(), WeatherUIEvent.Search("  Paris ")),
        )
    }

    @Test
    fun `blank search shows an error and does not fetch`() {
        val state = WeatherUIState()
        assertEquals(
            next(state, effects = listOf(WeatherUIEffect.ShowError(WeatherMessage.EMPTY_SEARCH))),
            reduce(state, WeatherUIEvent.Search("   ")),
        )
    }

    @Test
    fun `one-character search shows an error and does not fetch`() {
        val state = WeatherUIState()
        assertEquals(
            next(state, effects = listOf(WeatherUIEffect.ShowError(WeatherMessage.SHORT_SEARCH))),
            reduce(state, WeatherUIEvent.Search("P")),
        )
    }

    @Test
    fun `selecting a history item fetches without saving`() {
        assertEquals(
            next(
                state = WeatherUIState(query = "Rome", loadState = LoadState.Loading, requestId = 1, target = WeatherTarget.City("Rome")),
                commands = listOf(WeatherCommand.Track(WeatherAnalyticsEvent.RecentSearchOpened), WeatherCommand.FetchWeather(1, WeatherTarget.City("Rome"))),
            ),
            reduce(WeatherUIState(), WeatherUIEvent.OnSelectedItems(rome)),
        )
    }

    @Test
    fun `closing the search after a city that was not found brings back the weather`() {
        val here = WeatherTarget.Coordinates(lat = 41.3, lon = 19.8)
        val loaded = reduce(
            WeatherUIState(requestId = 1, target = here),
            WeatherUIEvent.WeatherLoaded(1, PreviewData.weather.name, PreviewData.weather, forecast),
        ).state
        val searching = reduce(loaded, WeatherUIEvent.Search("Osloo")).state
        val notFound = reduce(searching, WeatherUIEvent.WeatherFailed(2, "404", isNotFound = true)).state
        assertEquals("Osloo", notFound.query)

        assertEquals(next(loaded.copy(requestId = 2)), reduce(notFound, WeatherUIEvent.OnSearchDismissed))
    }

    @Test
    fun `closing the search otherwise changes nothing`() {
        val notFound = WeatherUIState(query = "Osloo", loadState = LoadState.Error(null, isNotFound = true))
        val offline = WeatherUIState(weatherUiModel = weather, loadState = LoadState.Error("offline"))
        for (state in listOf(notFound, offline, WeatherUIState(weatherUiModel = weather, loadState = LoadState.Success))) {
            assertEquals(next(state), reduce(state, WeatherUIEvent.OnSearchDismissed))
        }
    }

    @Test
    fun `retry refetches the current query without saving`() {
        val failed = WeatherUIState(query = "Paris", requestId = 3, loadState = LoadState.Error("boom"), target = WeatherTarget.City("Paris"))
        assertEquals(
            next(
                state = failed.copy(requestId = 4, loadState = LoadState.Loading, target = WeatherTarget.City("Paris")),
                commands = listOf(WeatherCommand.Track(WeatherAnalyticsEvent.RetryTapped), WeatherCommand.FetchWeather(4, WeatherTarget.City("Paris"))),
            ),
            reduce(failed, WeatherUIEvent.OnRetry),
        )
    }

    @Test
    fun `retry at the current location stays there`() {
        val here = WeatherTarget.Coordinates(lat = 41.3, lon = 19.8)
        val failed = WeatherUIState(requestId = 1, loadState = LoadState.Error("offline"), target = here)
        assertEquals(
            next(
                state = failed.copy(requestId = 2, loadState = LoadState.Loading),
                commands = listOf(WeatherCommand.Track(WeatherAnalyticsEvent.RetryTapped), WeatherCommand.FetchWeather(2, here)),
            ),
            reduce(failed, WeatherUIEvent.OnRetry),
        )
    }

    // ---- suggestions ----

    private val ontario = CoordinatesUiModel(lon = -81.23, lat = 42.98)
    private val london = CitySuggestionUiModel("London", "Ontario, Canada", ontario)
    private val londrina = CitySuggestionUiModel("Londrina", "Paraná, Brazil", CoordinatesUiModel(lon = -51.16, lat = -23.31))
    private val londonPlace = WeatherTarget.Place("London", "Ontario, Canada", lat = 42.98, lon = -81.23)

    @Test
    fun `typing asks for suggestions from the third letter, and keeps the old ones until then`() {
        val two = reduce(WeatherUIState(), WeatherUIEvent.OnSearchTextChanged(" Lo"))
        assertEquals(next(WeatherUIState(searchText = "Lo")), two)

        val shown = WeatherUIState(searchText = "Lon", suggestions = listOf(london))
        assertEquals(
            next(shown.copy(searchText = "Lond", isLoadingSuggestions = true), commands = listOf(WeatherCommand.FetchSuggestions("Lond"))),
            reduce(shown, WeatherUIEvent.OnSearchTextChanged("Lond")),
        )
        assertEquals(next(shown), reduce(shown, WeatherUIEvent.OnSearchTextChanged("Lon ")))
        assertEquals(next(WeatherUIState(searchText = "Lo")), reduce(shown.copy(isLoadingSuggestions = true), WeatherUIEvent.OnSearchTextChanged("Lo")))
    }

    @Test
    fun `only suggestions for the current text are shown`() {
        val state = WeatherUIState(searchText = "Lond", isLoadingSuggestions = true)
        assertEquals(
            next(WeatherUIState(searchText = "Lond", suggestions = listOf(london))),
            reduce(state, WeatherUIEvent.SuggestionsLoaded("Lond", listOf(london))),
        )
        assertEquals(next(state), reduce(state, WeatherUIEvent.SuggestionsLoaded("Lon", listOf(londrina))))
    }

    @Test
    fun `closing the search or searching drops the suggestions`() {
        val state = WeatherUIState(searchText = "Lond", suggestions = listOf(london), isLoadingSuggestions = true)
        assertEquals(next(WeatherUIState()), reduce(state, WeatherUIEvent.OnSearchDismissed))

        val searching = reduce(state, WeatherUIEvent.Search("Lond")).state
        assertEquals(emptyList<CitySuggestionUiModel>(), searching.suggestions)
        assertEquals(next(searching), reduce(searching, WeatherUIEvent.SuggestionsLoaded("Lond", listOf(london))))
    }

    @Test
    fun `a suggestion is fetched, named and saved as the exact place`() {
        val selected = reduce(
            WeatherUIState(searchText = "Lond", suggestions = listOf(london)),
            WeatherUIEvent.OnSuggestionSelected(london),
        )
        assertEquals(
            next(
                state = WeatherUIState(query = "London", requestId = 1, pendingSave = "London", target = londonPlace),
                commands = listOf(WeatherCommand.Track(WeatherAnalyticsEvent.CitySuggestionOpened), WeatherCommand.FetchWeather(1, londonPlace)),
            ),
            selected,
        )

        val loaded = reduce(selected.state, WeatherUIEvent.WeatherLoaded(1, "Tirana", PreviewData.weather, forecast))
        assertEquals("London", loaded.state.query)
        assertEquals("London", loaded.state.weatherUiModel?.name)
        assertEquals(listOf(loadedCity, WeatherCommand.SaveQuery("London", londonPlace)), loaded.commands)
    }

    @Test
    fun `a default city with a known place is fetched from there`() {
        val event = WeatherUIEvent.DefaultCityResolved(requestId = 1, city = "London", coordinates = ontario)
        assertEquals(londonPlace.copy(region = ""), reduce(WeatherUIState(requestId = 1), event).state.target)
    }

    @Test
    fun `an earlier search with a known place is fetched from there`() {
        val saved = CacheSearchUiModel(id = 3, query = "London", region = "Ontario, Canada", coordinates = ontario)
        assertEquals(londonPlace, reduce(WeatherUIState(), WeatherUIEvent.OnSelectedItems(saved)).state.target)
    }

    @Test
    fun `suggestions are shown with the matching earlier searches, and none twice`() {
        val saved = CacheSearchUiModel(id = 3, query = "London", region = "Ontario, Canada", coordinates = ontario)
        val typing = WeatherUIState(searchText = "lon", cacheSearch = listOf(paris, saved))
        assertEquals(listOf(paris, saved), typing.shownSearches)
        assertEquals(listOf(saved), typing.copy(isLoadingSuggestions = true).shownSearches)

        val suggested = typing.copy(suggestions = listOf(london, londrina))
        assertEquals(listOf(saved), suggested.shownSearches)
        assertEquals(listOf(londrina), suggested.shownSuggestions)
    }

    // ---- language ----

    @Test
    fun `another language fetches the same place again, also while it loads`() {
        val oslo = WeatherTarget.City("Oslo")
        val loaded = WeatherUIState(requestId = 1, loadState = LoadState.Success, target = oslo, language = "en")
        for (state in listOf(loaded, loaded.copy(loadState = LoadState.Loading, pendingSave = "Oslo"))) {
            assertEquals(
                next(
                    state = state.copy(requestId = 2, loadState = LoadState.Loading, language = "it"),
                    commands = listOf(WeatherCommand.FetchWeather(2, oslo)),
                ),
                reduce(state, WeatherUIEvent.OnLanguageShown("it")),
            )
        }
    }

    @Test
    fun `the first or the same language fetches nothing`() {
        val state = WeatherUIState(requestId = 1, loadState = LoadState.Success, target = WeatherTarget.City("Oslo"))
        assertEquals(next(state.copy(language = "en")), reduce(state, WeatherUIEvent.OnLanguageShown("en")))
        val english = state.copy(language = "en")
        assertEquals(next(english), reduce(english, WeatherUIEvent.OnLanguageShown("en")))
        // Still finding out where to start: that fetch will use the new language
        val starting = english.copy(target = null)
        assertEquals(next(starting.copy(language = "it")), reduce(starting, WeatherUIEvent.OnLanguageShown("it")))
    }

    @Test
    fun `another weather model loads the same place again, the first or the same one does not`() {
        val oslo = WeatherTarget.City("Oslo")
        val state = WeatherUIState(requestId = 1, loadState = LoadState.Success, target = oslo)
        val ecmwf = state.copy(weatherModel = WeatherModel.ECMWF)
        assertEquals(next(ecmwf), reduce(state, WeatherUIEvent.WeatherModelChanged(WeatherModel.ECMWF)))
        assertEquals(next(ecmwf), reduce(ecmwf, WeatherUIEvent.WeatherModelChanged(WeatherModel.ECMWF)))
        assertEquals(
            next(
                state = ecmwf.copy(requestId = 2, loadState = LoadState.Loading, weatherModel = WeatherModel.GFS),
                commands = listOf(WeatherCommand.FetchWeather(2, oslo)),
            ),
            reduce(ecmwf, WeatherUIEvent.WeatherModelChanged(WeatherModel.GFS)),
        )
    }

    // ---- results ----

    @Test
    fun `successful load shows the weather and saves the pending query`() {
        val loading = WeatherUIState(query = "paris", requestId = 1, pendingSave = "paris")
        assertEquals(
            next(
                state = WeatherUIState(
                    query = "Paris",
                    weatherUiModel = weather,
                    forecastUiModel = forecast,
                    loadState = LoadState.Success,
                    requestId = 1,
                ),
                commands = listOf(loadedCity, WeatherCommand.SaveQuery("paris")),
            ),
            reduce(loading, WeatherUIEvent.WeatherLoaded(1, "Paris", weather, forecast)),
        )
    }

    @Test
    fun `successful load without a pending save saves nothing`() {
        val next = reduce(WeatherUIState(requestId = 1), WeatherUIEvent.WeatherLoaded(1, "Rome", weather, forecast))
        assertEquals(listOf<WeatherCommand>(loadedCity), next.commands)
    }

    @Test
    fun `failed load shows the error and drops the pending save`() {
        val loading = WeatherUIState(requestId = 1, pendingSave = "Paris")
        assertEquals(
            next(
                state = WeatherUIState(requestId = 1, loadState = LoadState.Error("Not found")),
                commands = listOf(WeatherCommand.Track(WeatherAnalyticsEvent.WeatherFailed(WeatherAnalyticsEvent.Reason.OTHER))),
            ),
            reduce(loading, WeatherUIEvent.WeatherFailed(1, "Not found")),
        )
    }

    @Test
    fun `stale results are ignored`() {
        val state = WeatherUIState(requestId = 2, loadState = LoadState.Loading, pendingSave = "Rome")
        assertEquals(next(state), reduce(state, WeatherUIEvent.WeatherLoaded(1, "Paris", weather, forecast)))
        assertEquals(next(state), reduce(state, WeatherUIEvent.WeatherFailed(1, "boom")))
    }

    @Test
    fun `Paris then Rome - only Rome is shown and saved`() {
        val afterParis = reduce(WeatherUIState(), WeatherUIEvent.Search("Paris")).state
        val afterRome = reduce(afterParis, WeatherUIEvent.Search("Rome")).state
        val parisArrivesLate = reduce(afterRome, WeatherUIEvent.WeatherLoaded(1, "Paris", weather, forecast))
        val romeArrives = reduce(parisArrivesLate.state, WeatherUIEvent.WeatherLoaded(2, "Rome", weather, forecast))

        assertEquals(next(afterRome), parisArrivesLate)
        assertEquals("Rome", romeArrives.state.query)
        assertEquals(listOf(loadedCity, WeatherCommand.SaveQuery("Rome")), romeArrives.commands)
    }

    // ---- history ----

    @Test
    fun `history changes replace the list`() {
        assertEquals(
            next(WeatherUIState(cacheSearch = listOf(paris, rome))),
            reduce(WeatherUIState(cacheSearch = listOf(paris)), WeatherUIEvent.HistoryChanged(listOf(paris, rome))),
        )
    }

    @Test
    fun `history failure shows an error`() {
        val state = WeatherUIState()
        assertEquals(
            next(state, effects = listOf(WeatherUIEffect.ShowError(WeatherMessage.HISTORY_FAILED))),
            reduce(state, WeatherUIEvent.HistoryFailed("disk full")),
        )
    }

    @Test
    fun `deleting an item removes it and asks the executor to delete it`() {
        assertEquals(
            next(
                state = WeatherUIState(cacheSearch = listOf(rome)),
                commands = listOf(WeatherCommand.Track(WeatherAnalyticsEvent.RecentSearchDeleted), WeatherCommand.DeleteQuery(paris)),
            ),
            reduce(WeatherUIState(cacheSearch = listOf(paris, rome)), WeatherUIEvent.OnDeleteCacheSearch(paris)),
        )
    }

    @Test
    fun `deleting the last item also shows a toast`() {
        assertEquals(
            next(
                state = WeatherUIState(cacheSearch = emptyList()),
                effects = listOf(WeatherUIEffect.ShowToast(WeatherMessage.HISTORY_CLEARED)),
                commands = listOf(WeatherCommand.Track(WeatherAnalyticsEvent.RecentSearchDeleted), WeatherCommand.DeleteQuery(paris)),
            ),
            reduce(WeatherUIState(cacheSearch = listOf(paris)), WeatherUIEvent.OnDeleteCacheSearch(paris)),
        )
    }

    @Test
    fun `failed delete puts the item back and shows an error`() {
        assertEquals(
            next(
                state = WeatherUIState(cacheSearch = listOf(rome, paris)),
                effects = listOf(WeatherUIEffect.ShowError(WeatherMessage.DELETE_FAILED)),
            ),
            reduce(WeatherUIState(cacheSearch = listOf(rome)), WeatherUIEvent.DeleteFailed(paris, "locked")),
        )
    }

    @Test
    fun `failed delete does not duplicate an item the history already restored`() {
        val state = WeatherUIState(cacheSearch = listOf(paris))
        assertEquals(
            next(state, effects = listOf(WeatherUIEffect.ShowError(WeatherMessage.DELETE_FAILED))),
            reduce(state, WeatherUIEvent.DeleteFailed(paris, "locked")),
        )
    }
}
