package com.deino.core.prayer.reminder

import com.deino.core.prayer.domain.DaySchedule
import com.deino.core.prayer.domain.Prayer
import kotlinx.datetime.LocalDateTime

/** Satu pengingat waktu sholat. */
data class PrayerReminder(val prayer: Prayer, val at: LocalDateTime, val locationName: String)

/** Penjadwal notifikasi milik platform (AlarmManager di Android, UNUserNotificationCenter di iOS). */
interface PrayerReminderScheduler {
    /** Ganti semua pengingat yang terjadwal dengan [reminders] (urut waktu). */
    suspend fun replaceAll(reminders: List<PrayerReminder>)

    /** Android 12+ butuh izin "Alarm & pengingat" agar notifikasi tepat waktu. */
    fun canScheduleExact(): Boolean

    fun openExactAlarmSettings()
}

/** Pengingat sholat yang aktif setelah [now], dari jadwal beberapa hari yang sudah tersimpan. */
internal fun upcomingReminders(
    now: LocalDateTime,
    schedules: List<DaySchedule>,
    enabled: Set<Prayer>,
    locationName: String,
): List<PrayerReminder> = schedules.sortedBy { it.date }.flatMap { day ->
    Prayer.entries.filter { it in enabled }.map { PrayerReminder(it, day.dateTimeOf(it), locationName) }
}.filter { it.at > now }
