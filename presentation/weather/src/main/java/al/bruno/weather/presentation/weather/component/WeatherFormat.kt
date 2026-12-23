package al.bruno.weather.presentation.weather.component

import java.text.NumberFormat
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

private val HourMinute = DateTimeFormatter.ofPattern("HH:mm")

internal fun Double.toDegrees(): String = "${roundToInt()}\u00B0"

/** Formats a UTC time from the API as the clock time of a city [offsetSeconds] away from UTC. */
internal fun LocalDateTime.toCityTime(offsetSeconds: Int): String =
    plusSeconds(offsetSeconds.toLong()).format(HourMinute)

/** Like [toCityTime], with the short day name: Thu 14:00. */
internal fun LocalDateTime.toCityDayTime(offsetSeconds: Int, locale: Locale): String =
    plusSeconds(offsetSeconds.toLong()).format(DateTimeFormatter.ofPattern("EEE HH:mm", locale))

/** Index of the nearest of the eight compass points, clockwise from north: 180 -> 4, south. */
internal fun compassPoint(degrees: Int): Int = (degrees.mod(360) / 45.0).roundToInt() % 8

/** Meters as kilometers, without a needless ".0": 10000 -> 10, 2500 -> 2.5. */
internal fun Int.metersToKm(locale: Locale): String =
    NumberFormat.getNumberInstance(locale).apply { maximumFractionDigits = 1 }.format(this / 1000.0)
