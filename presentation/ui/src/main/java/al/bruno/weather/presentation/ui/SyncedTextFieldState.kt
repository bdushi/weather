package al.bruno.weather.presentation.ui

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow

/**
 * A text field state for a [text] that lives in a ViewModel: typing goes to [onTextChange], and any
 * other change of [text] goes into the field.
 */
@Composable
fun rememberSyncedTextFieldState(text: String, onTextChange: (String) -> Unit): TextFieldState {
    val field = remember { TextFieldState(text) }
    val sync = remember { TextSync(text) }
    val currentOnTextChange by rememberUpdatedState(onTextChange)
    LaunchedEffect(text) {
        if (sync.shouldShow(text)) field.setTextAndPlaceCursorAtEnd(text)
    }
    LaunchedEffect(field) {
        snapshotFlow { field.text.toString() }.collect { if (sync.isTyped(it)) currentOnTextChange(it) }
    }
    return field
}

/**
 * Tells typing apart from changes made by the app. What was typed comes back from the ViewModel a
 * moment later; showing it again then would undo letters typed in between.
 *
 * - [isTyped]: The field now contains [text]: true if the user typed it.
 * - [shouldShow]: The ViewModel now has [text]: true if the field has to change to it.
 *
 * @property pending Typed, but not yet back from the ViewModel.
 */
internal class TextSync(private var fieldText: String) {
    private val pending = ArrayDeque<String>()

    fun isTyped(text: String): Boolean {
        if (text == fieldText) return false
        fieldText = text
        pending += text
        return true
    }

    fun shouldShow(text: String): Boolean {
        val echo = pending.indexOf(text)
        if (echo >= 0) {
            repeat(echo + 1) { pending.removeFirst() } // Skipped ones were replaced by later typing
            return false
        }
        pending.clear()
        if (text == fieldText) return false
        fieldText = text
        return true
    }
}
