package com.deino.core.prayer.domain

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.atTime

/** Lima sholat wajib, urut sesuai waktunya. */
enum class Prayer(val label: String) {
    Subuh("Subuh"),
    Dzuhur("Dzuhur"),
    Ashar("Ashar"),
    Maghrib("Maghrib"),
    Isya("Isya"),
}

data class DaySchedule(
    val date: LocalDate,
    val imsak: LocalTime,
    val terbit: LocalTime,
    val dhuha: LocalTime,
    /** Waktu tiap sholat wajib. */
    val prayers: Map<Prayer, LocalTime>,
) {
    fun timeOf(prayer: Prayer): LocalTime = prayers.getValue(prayer)

    fun dateTimeOf(prayer: Prayer): LocalDateTime = date.atTime(timeOf(prayer))
}

/** Sholat berikutnya dan kapan; setelah Isya ini adalah Subuh besok. */
data class UpcomingPrayer(val prayer: Prayer, val at: LocalDateTime, val isTomorrow: Boolean)

fun DaySchedule.upcoming(now: LocalDateTime, tomorrow: DaySchedule? = null): UpcomingPrayer {
    Prayer.entries.firstOrNull { dateTimeOf(it) > now }?.let { return UpcomingPrayer(it, dateTimeOf(it), false) }
    val subuh = tomorrow?.dateTimeOf(Prayer.Subuh)
        ?: LocalDate.fromEpochDays(date.toEpochDays() + 1).atTime(timeOf(Prayer.Subuh))
    return UpcomingPrayer(Prayer.Subuh, subuh, isTomorrow = true)
}

/** Sholat yang waktunya sudah masuk dan boleh ditandai. */
fun DaySchedule.hasStarted(prayer: Prayer, now: LocalDateTime): Boolean =
    now.date > date || (now.date == date && now.time >= timeOf(prayer))
