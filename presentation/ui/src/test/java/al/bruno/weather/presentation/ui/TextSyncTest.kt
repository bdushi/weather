package al.bruno.weather.presentation.ui

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TextSyncTest {

    private val sync = TextSync("")

    @Test
    fun `typing is reported and doesn't change the field when it comes back`() {
        assertTrue(sync.isTyped("O"))
        assertFalse(sync.shouldShow("O"))
    }

    @Test
    fun `fast typing isn't undone by an older text coming back`() {
        sync.isTyped("O")
        sync.isTyped("Os")
        assertFalse(sync.shouldShow("O"))
        sync.isTyped("Osl")
        assertFalse(sync.shouldShow("Osl")) // "Os" was skipped
    }

    @Test
    fun `a picked city replaces what was typed, and isn't reported as typing`() {
        sync.isTyped("Os")
        assertTrue(sync.shouldShow("Paris"))
        assertFalse(sync.isTyped("Paris"))
        assertTrue(sync.isTyped("Pari"))
    }

    @Test
    fun `an unchanged text does nothing`() {
        assertFalse(sync.isTyped(""))
        assertFalse(sync.shouldShow(""))
    }
}
