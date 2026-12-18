package com.deino.core.prayer.reminder

import com.deino.core.datastore.AdzanMode
import com.deino.core.prayer.domain.DaySchedule
import com.deino.core.prayer.domain.Prayer
import kotlinx.datetime.LocalDateTime

/** Satu pengingat waktu sholat. */
data class PrayerReminder(val prayer: Prayer, val at: LocalDateTime, val locationName: String)

/**
 * Satu notifikasi terjadwal. [slot] memisahkan jenis pengingat: 0 sampai 4 untuk sholat (urutan [Prayer]),
 * [TILAWAH_SLOT] untuk pengingat tilawah harian.
 */
data class Reminder(
    val slot: Int,
    val title: String,
    val body: String,
    val at: LocalDateTime,
    val sound: ReminderSound = ReminderSound.Default,
)

/**
 * Suara pengingat. Adzan Subuh dibedakan karena ada lafaz "ash-shalatu khairum minan naum".
 * [Takbir] hanya takbir pembuka (Allahu Akbar 2x), sama untuk semua sholat.
 */
enum class ReminderSound { Default, Adzan, AdzanSubuh, Takbir }

const val TILAWAH_SLOT = 5
const val REMINDER_SLOTS = 6

internal fun PrayerReminder.toReminder(adzan: AdzanMode): Reminder = Reminder(
    slot = prayer.ordinal,
    title = "Waktunya sholat ${prayer.label}",
    body = "${at.hour.toString().padStart(2, '0')}:${at.minute.toString().padStart(2, '0')} · $locationName",
    at = at,
    sound = when (adzan) {
        AdzanMode.OFF -> ReminderSound.Default
        AdzanMode.TAKBIR -> ReminderSound.Takbir
        AdzanMode.FULL -> if (prayer == Prayer.Subuh) ReminderSound.AdzanSubuh else ReminderSound.Adzan
    },
)

/** Penjadwal notifikasi milik platform (AlarmManager di Android, UNUserNotificationCenter di iOS). */
interface PrayerReminderScheduler {
    /** Ganti semua pengingat yang terjadwal dengan [reminders] (urut waktu). */
    suspend fun replaceAll(reminders: List<Reminder>)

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
