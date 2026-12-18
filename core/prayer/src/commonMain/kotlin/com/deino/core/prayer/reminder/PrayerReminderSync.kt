package com.deino.core.prayer.reminder

import co.touchlab.kermit.Logger
import com.deino.core.datastore.AppSettingsRepository
import com.deino.core.prayer.domain.PrayerRepository
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.atTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock

/**
 * Menyusun ulang pengingat sholat dari jadwal tersimpan.
 * Dipanggil saat aplikasi dibuka, saat pengaturan berubah, saat pengingat berbunyi, dan setelah HP menyala ulang.
 */
class PrayerReminderSync internal constructor(
    private val repository: PrayerRepository,
    private val settings: AppSettingsRepository,
    private val scheduler: PrayerReminderScheduler,
    private val clock: Clock = Clock.System,
) {
    private val mutex = Mutex()

    suspend fun sync() = mutex.withLock {
        val location = repository.location.first()
        val enabled = repository.reminders.first()
        val tilawahMinute = settings.tilawahReminderMinute.first()
        val adzan = settings.adzanSound.first()
        val now = clock.now().toLocalDateTime(TimeZone.currentSystemDefault())
        val days = (0 until DAYS_AHEAD).map { LocalDate.fromEpochDays(now.date.toEpochDays() + it) }
        val prayerReminders = if (location != null && enabled.isNotEmpty()) {
            // Unduh bulan ini dan bulan depan bila perlu; gagal (offline) tidak apa, pakai yang ada.
            repository.ensureSchedule(location.id, days.first())
            repository.ensureSchedule(location.id, days.last())
            val schedules = days.mapNotNull { repository.schedule(location.id, it).first() }
            upcomingReminders(now, schedules, enabled, location.name).map { it.toReminder(adzan) }
        } else {
            emptyList()
        }
        val tilawahReminders = tilawahMinute?.let { tilawahReminders(now, days, it) }.orEmpty()
        val reminders = (prayerReminders + tilawahReminders).sortedBy { it.at }
        scheduler.replaceAll(reminders)
        Logger.d("PrayerReminderSync") { "${reminders.size} pengingat dijadwalkan" }
    }

    /** Sinkronkan setiap kali lokasi atau pilihan pengingat berubah. Berjalan selama coroutine pemanggil hidup. */
    suspend fun syncOnChanges() {
        combine(
            repository.location,
            repository.reminders,
            settings.tilawahReminderMinute,
            settings.adzanSound,
        ) { location, reminders, tilawah, adzan ->
            listOf(location, reminders, tilawah, adzan)
        }
            .distinctUntilChanged()
            .collect { sync() }
    }

    private companion object {
        /** iOS hanya bisa menjadwalkan ulang saat aplikasi dibuka, jadi siapkan seminggu. */
        const val DAYS_AHEAD = 7
    }
}

/** Pengingat tilawah harian pada menit ke-[minuteOfDay], yang masih akan datang. */
internal fun tilawahReminders(now: LocalDateTime, days: List<LocalDate>, minuteOfDay: Int): List<Reminder> =
    days.map { it.atTime(LocalTime(minuteOfDay / 60, minuteOfDay % 60)) }
        .filter { it > now }
        .map { Reminder(TILAWAH_SLOT, "Waktunya tilawah", "Yuk lanjutkan bacaan Al-Qur'an hari ini.", it) }
