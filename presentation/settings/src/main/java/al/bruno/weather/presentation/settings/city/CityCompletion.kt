package al.bruno.weather.presentation.settings.city

import java.text.Normalizer

/** What is left of this name after [typed], or null if it starts differently. Accents and case don't matter. */
internal fun String.restAfter(typed: String): String? =
    if (typed.isNotBlank() && take(typed.length).plain().equals(typed.plain(), ignoreCase = true)) drop(typed.length)
    else null

private fun String.plain() = Normalizer.normalize(this, Normalizer.Form.NFD).replace(Accents, "")

private val Accents = Regex("\\p{M}+")
