package com.deino.feature.fasting

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.plus

/** Puasa sunnah Senin atau Kamis berikutnya. Hari ini dihitung selama belum lewat Maghrib. */
internal fun nextSeninKamis(now: LocalDateTime, maghribToday: LocalTime?): LocalDate {
    val today = now.date
    val todayStillOpen = maghribToday == null || now.time < maghribToday
    if (today.isSeninKamis() && todayStillOpen) return today
    return generateSequence(today.plus(1, DateTimeUnit.DAY)) { it.plus(1, DateTimeUnit.DAY) }.first { it.isSeninKamis() }
}

internal fun LocalDate.isSeninKamis(): Boolean = dayOfWeek == DayOfWeek.MONDAY || dayOfWeek == DayOfWeek.THURSDAY

private val MONTHS = listOf(
    "Januari", "Februari", "Maret", "April", "Mei", "Juni",
    "Juli", "Agustus", "September", "Oktober", "November", "Desember",
)

/** "Hari ini, 14 Desember", "Besok, 17 Desember", atau "Senin, 21 Desember". */
internal fun dayLabel(date: LocalDate, today: LocalDate): String {
    val gap = date.toEpochDays() - today.toEpochDays()
    val prefix = when (gap) {
        0L -> "Hari ini"
        1L -> "Besok"
        else -> if (date.dayOfWeek == DayOfWeek.MONDAY) "Senin" else "Kamis"
    }
    return "$prefix, ${date.day} ${MONTHS[date.month.ordinal]}"
}

/** Pilihan menu harian yang tetap sepanjang hari: [shift] menggeser bila pengguna minta ganti. */
internal fun pickIndex(date: LocalDate, size: Int, shift: Int): Int = ((date.toEpochDays() + shift) % size).toInt().let {
    if (it < 0) it + size else it
}
