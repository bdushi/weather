package al.bruno.weather.presentation.settings.city

import al.bruno.weather.core.viewmodel.Next
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CityReducerTest {

    private fun reduce(state: CityUIState, event: CityUIEvent) = CityReducer.reduce(state, event)

    private fun next(
        state: CityUIState,
        effects: List<CityUIEffect> = emptyList(),
        commands: List<CityCommand> = emptyList(),
    ) = Next(state, effects, commands)

    private fun typed(text: String) = CityUIState(text = text, useLocation = false)
    private val located = CityUIState(hasLocationPermission = true, detectedCity = "Tirana")

    @Test
    fun `the city at the current location fills the text field`() {
        val asked = reduce(CityUIState(), CityUIEvent.PermissionChanged(granted = true))
        assertEquals(
            next(CityUIState(hasLocationPermission = true, detecting = true), commands = listOf(CityCommand.DetectCity)),
            asked,
        )
        val found = reduce(asked.state, CityUIEvent.CityDetected("Tirana"))
        assertEquals(next(located), found)
        assertEquals("Tirana", found.state.fieldText)
    }

    @Test
    fun `a detected city doesn't replace what the user typed`() {
        val state = typed("Os").copy(hasLocationPermission = true, detecting = true)
        assertEquals("Os", reduce(state, CityUIEvent.CityDetected("Tirana")).state.fieldText)
    }

    @Test
    fun `clearing the detected city leaves the field empty`() {
        val state = reduce(located, CityUIEvent.OnTextChange("")).state
        assertEquals("", state.fieldText)
        assertFalse(state.hasChoice)
    }

    @Test
    fun `without the permission nothing is detected`() {
        assertEquals("", reduce(located, CityUIEvent.PermissionChanged(granted = false)).state.fieldText)
        assertEquals(next(CityUIState()), reduce(CityUIState(), CityUIEvent.CityDetected("Tirana")))
    }

    @Test
    fun `the untouched detected city keeps following the location`() {
        assertEquals(next(located, commands = listOf(CityCommand.SaveCity(null))), reduce(located, CityUIEvent.OnSave))
    }

    @Test
    fun `nothing is saved without a choice`() {
        val detecting = CityUIState(hasLocationPermission = true, detecting = true)
        for (state in listOf(CityUIState(), detecting, typed(" "))) {
            assertFalse(state.hasChoice)
            assertEquals(next(state), reduce(state, CityUIEvent.OnSave))
        }
        assertTrue(located.hasChoice)
        assertTrue(typed("Oslo").hasChoice)
    }

    @Test
    fun `picking the location again retries when no city was found`() {
        val notFound = CityUIState(hasLocationPermission = true)
        assertEquals(
            next(notFound.copy(detecting = true), commands = listOf(CityCommand.DetectCity)),
            reduce(notFound, CityUIEvent.OnUseLocation),
        )
        assertEquals(next(located), reduce(located, CityUIEvent.OnUseLocation))
    }

    @Test
    fun `suggested cities are saved right away, others are looked up first`() {
        assertEquals(
            next(typed("Tokyo"), commands = listOf(CityCommand.SaveCity("Tokyo"))),
            reduce(typed("Tokyo"), CityUIEvent.OnSave),
        )
        val checking = typed(" Oslo ").copy(check = CityCheck.CHECKING)
        assertEquals(next(checking, commands = listOf(CityCommand.CheckCity("Oslo"))), reduce(typed(" Oslo "), CityUIEvent.OnSave))
        assertEquals(next(checking), reduce(checking, CityUIEvent.OnSave))
        assertEquals(
            next(typed(" Oslo "), commands = listOf(CityCommand.SaveCity("Oslo"))),
            reduce(checking, CityUIEvent.CityChecked("Oslo", found = true)),
        )
    }

    @Test
    fun `an unknown city shows an error until it is changed`() {
        val notFound = reduce(typed("Osloo").copy(check = CityCheck.CHECKING), CityUIEvent.CityChecked("Osloo", found = false))
        assertEquals(
            next(
                state = typed("Osloo").copy(check = CityCheck.NOT_FOUND),
                commands = listOf(CityCommand.Track(CityAnalyticsEvent.NotFound)),
            ),
            notFound,
        )
        assertEquals(next(typed("Oslo")), reduce(notFound.state, CityUIEvent.OnTextChange("Oslo")))
    }

    @Test
    fun `a check for text that changed meanwhile is ignored`() {
        assertEquals(next(typed("Rome")), reduce(typed("Rome"), CityUIEvent.CityChecked("Oslo", found = true)))
    }

    @Test
    fun `the saved city is shown, unless the user was faster`() {
        assertEquals(next(typed("Paris").copy(savedCity = "Paris")), reduce(CityUIState(), CityUIEvent.SavedCityLoaded("Paris")))
        assertEquals("Rome", reduce(typed("Rome"), CityUIEvent.SavedCityLoaded("Paris")).state.text)
    }

    @Test
    fun `saving closes the selection, dismissing brings back the saved city`() {
        assertEquals(
            next(
                state = typed("Paris").copy(savedCity = "Paris"),
                effects = listOf(CityUIEffect.Saved),
                commands = listOf(CityCommand.Track(CityAnalyticsEvent.Chosen(CityAnalyticsEvent.Type.CITY))),
            ),
            reduce(typed("Paris"), CityUIEvent.Saved("Paris")),
        )
        assertEquals(
            next(CityUIState(savedCity = "Paris"), commands = listOf(CityCommand.LoadSavedCity)),
            reduce(typed("Ro").copy(savedCity = "Paris"), CityUIEvent.OnDismiss),
        )
    }
}
