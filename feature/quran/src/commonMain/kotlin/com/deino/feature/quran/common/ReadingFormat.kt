package com.deino.feature.quran.common

import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock
import kotlin.time.Instant

private const val ARABIC_DIGITS = "٠١٢٣٤٥٦٧٨٩"

/** 12 → "١٢". */
internal fun Int.toArabicDigits(): String = toString().map { ARABIC_DIGITS[it - '0'] }.joinToString("")

/** Penanda akhir ayat, contoh ﴿٣﴾. */
internal fun ayahEndMarker(number: Int): String = "\uFD3F${number.toArabicDigits()}\uFD3E"

private val MONTHS = listOf("Jan", "Feb", "Mar", "Apr", "Mei", "Jun", "Jul", "Agu", "Sep", "Okt", "Nov", "Des")

private fun daysAgo(epochMillis: Long, now: Instant, timeZone: TimeZone): Int {
    val then = Instant.fromEpochMilliseconds(epochMillis).toLocalDateTime(timeZone).date
    val today = now.toLocalDateTime(timeZone).date
    return (today.toEpochDays() - then.toEpochDays()).toInt()
}

/** "Hari ini", "Kemarin", "3 hari lalu", "Minggu lalu", lalu tanggal. Untuk daftar bookmark. */
internal fun relativeDay(
    epochMillis: Long,
    now: Instant = Clock.System.now(),
    timeZone: TimeZone = TimeZone.currentSystemDefault(),
): String {
    val days = daysAgo(epochMillis, now, timeZone)
    return when {
        days <= 0 -> "Hari ini"
        days == 1 -> "Kemarin"
        days < 7 -> "$days hari lalu"
        days < 14 -> "Minggu lalu"
        else -> {
            val date = Instant.fromEpochMilliseconds(epochMillis).toLocalDateTime(timeZone).date
            "${date.day} ${MONTHS[date.month.ordinal]}"
        }
    }
}

/** "hari ini 05.42", "kemarin 05.42", atau "3 hari lalu". Untuk posisi terakhir dibaca. */
internal fun relativeDayTime(
    epochMillis: Long,
    now: Instant = Clock.System.now(),
    timeZone: TimeZone = TimeZone.currentSystemDefault(),
): String {
    val days = daysAgo(epochMillis, now, timeZone)
    val time = Instant.fromEpochMilliseconds(epochMillis).toLocalDateTime(timeZone).time
    val clock = "${time.hour.toString().padStart(2, '0')}.${time.minute.toString().padStart(2, '0')}"
    return when {
        days <= 0 -> "hari ini $clock"
        days == 1 -> "kemarin $clock"
        else -> relativeDay(epochMillis, now, timeZone).lowercase()
    }
}

/** "18 Feb 2027". */
internal fun kotlinx.datetime.LocalDate.toShortDate(): String = "$day ${MONTHS[month.ordinal]} $year"
