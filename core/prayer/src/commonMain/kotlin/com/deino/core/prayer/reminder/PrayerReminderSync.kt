package com.deino.core.prayer.reminder

import co.touchlab.kermit.Logger
import com.deino.core.prayer.domain.PrayerRepository
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock

/**
 * Menyusun ulang pengingat sholat dari jadwal tersimpan.
 * Dipanggil saat aplikasi dibuka, saat pengaturan berubah, saat pengingat berbunyi, dan setelah HP menyala ulang.
 */
class PrayerReminderSync internal constructor(
    private val repository: PrayerRepository,
    private val scheduler: PrayerReminderScheduler,
    private val clock: Clock = Clock.System,
) {
    private val mutex = Mutex()

    suspend fun sync() = mutex.withLock {
        val location = repository.location.first()
        val enabled = repository.reminders.first()
        if (location == null || enabled.isEmpty()) {
            scheduler.replaceAll(emptyList())
            return@withLock
        }
        val now = clock.now().toLocalDateTime(TimeZone.currentSystemDefault())
        val days = (0 until DAYS_AHEAD).map { LocalDate.fromEpochDays(now.date.toEpochDays() + it) }
        // Unduh bulan ini dan bulan depan bila perlu; gagal (offline) tidak apa, pakai yang ada.
        repository.ensureSchedule(location.id, days.first())
        repository.ensureSchedule(location.id, days.last())
        val schedules = days.mapNotNull { repository.schedule(location.id, it).first() }
        val reminders = upcomingReminders(now, schedules, enabled, location.name)
        scheduler.replaceAll(reminders)
        Logger.d("PrayerReminderSync") { "${reminders.size} pengingat dijadwalkan" }
    }

    /** Sinkronkan setiap kali lokasi atau pilihan pengingat berubah. Berjalan selama coroutine pemanggil hidup. */
    suspend fun syncOnChanges() {
        combine(repository.location, repository.reminders) { location, reminders -> location to reminders }
            .distinctUntilChanged()
            .collect { sync() }
    }

    private companion object {
        /** iOS hanya bisa menjadwalkan ulang saat aplikasi dibuka, jadi siapkan seminggu. */
        const val DAYS_AHEAD = 7
    }
}
