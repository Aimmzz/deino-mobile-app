package com.deino.feature.home.presentation

import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime

/** "04:01". */
internal fun LocalTime.toClock(): String =
    "${hour.toString().padStart(2, '0')}:${minute.toString().padStart(2, '0')}"

/** "51 menit lagi", "2 jam 5 menit lagi", atau "Sebentar lagi". */
internal fun countdown(now: LocalDateTime, at: LocalDateTime): String {
    val minutes = (at.date.toEpochDays() - now.date.toEpochDays()) * MINUTES_PER_DAY +
        (at.time.toSecondOfDay() - now.time.toSecondOfDay()) / 60
    val hours = minutes / 60
    val rest = minutes % 60
    return when {
        minutes < 1 -> "Sebentar lagi"
        hours == 0L -> "$rest menit lagi"
        rest == 0L -> "$hours jam lagi"
        else -> "$hours jam $rest menit lagi"
    }
}

private const val MINUTES_PER_DAY = 24 * 60
