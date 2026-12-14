package com.deino.feature.prayer.schedule

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.deino.core.common.result.AppError
import com.deino.core.common.result.AppResult
import com.deino.core.datastore.PrayerLocation
import com.deino.core.prayer.domain.DaySchedule
import com.deino.core.prayer.domain.Prayer
import com.deino.core.prayer.domain.PrayerRepository
import com.deino.core.prayer.domain.UpcomingPrayer
import com.deino.core.prayer.domain.hasStarted
import com.deino.core.prayer.domain.upcoming
import com.deino.core.prayer.reminder.PrayerReminderScheduler
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock

sealed interface PrayerUiState {
    data object Loading : PrayerUiState

    /** Lokasi belum dipilih. */
    data object NoLocation : PrayerUiState

    data class Failed(val location: PrayerLocation, val offline: Boolean) : PrayerUiState

    data class Ready(
        val location: PrayerLocation,
        val now: LocalDateTime,
        val schedule: DaySchedule,
        val upcoming: UpcomingPrayer,
        val prayed: Set<Prayer>,
        val reminders: Set<Prayer>,
        /** Pengingat aktif tapi izin alarm tepat waktu belum ada (Android 12+). */
        val reminderMayBeLate: Boolean,
        val notificationDenied: Boolean,
    ) : PrayerUiState {
        fun canMark(prayer: Prayer): Boolean = schedule.hasStarted(prayer, now)
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class PrayerViewModel(
    private val repository: PrayerRepository,
    private val scheduler: PrayerReminderScheduler,
    private val clock: Clock = Clock.System,
) : ViewModel() {

    private val retry = MutableStateFlow(0)
    private val fetchError = MutableStateFlow<AppError?>(null)
    private val notificationDenied = MutableStateFlow(false)

    private val reminderState: Flow<ReminderState> = combine(
        repository.reminders,
        notificationDenied,
    ) { reminders, denied -> ReminderState(reminders, denied) }

    /** Jam berjalan; cukup tiap 15 detik untuk hitung mundur dalam menit. */
    private val now: Flow<LocalDateTime> = flow {
        while (true) {
            emit(clock.now().toLocalDateTime(TimeZone.currentSystemDefault()))
            delay(TICK_MS)
        }
    }

    val state: StateFlow<PrayerUiState> = combine(
        repository.location,
        now.map { it.date }.distinctUntilChanged(),
        retry,
    ) { location, today, _ -> location to today }
        .flatMapLatest { (location, today) ->
            if (location == null) return@flatMapLatest flowOf(PrayerUiState.NoLocation)
            val tomorrow = LocalDate.fromEpochDays(today.toEpochDays() + 1)
            combine(
                repository.schedule(location.id, today),
                repository.schedule(location.id, tomorrow),
                repository.prayedOn(today),
                now,
                combine(fetchError, reminderState) { error, reminders -> error to reminders },
            ) { schedule, tomorrowSchedule, prayed, time, (error, reminders) ->
                when {
                    schedule != null -> PrayerUiState.Ready(
                        location = location,
                        now = time,
                        schedule = schedule,
                        upcoming = schedule.upcoming(time, tomorrowSchedule),
                        prayed = prayed,
                        reminders = reminders.enabled,
                        // Dibaca ulang tiap detak jam, jadi ikut berubah setelah kembali dari pengaturan.
                        reminderMayBeLate = reminders.enabled.isNotEmpty() && !scheduler.canScheduleExact(),
                        notificationDenied = reminders.notificationDenied,
                    )
                    error != null -> PrayerUiState.Failed(location, offline = error == AppError.Offline)
                    else -> PrayerUiState.Loading
                }
            }.onStart { fetch(location.id, today, tomorrow) }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), PrayerUiState.Loading)

    private fun fetch(locationId: String, today: LocalDate, tomorrow: LocalDate) {
        viewModelScope.launch {
            fetchError.value = null
            val result = repository.ensureSchedule(locationId, today)
            fetchError.value = (result as? AppResult.Failure)?.error
            // Besok bisa jatuh di bulan berikutnya; gagal di sini tidak mengganggu jadwal hari ini.
            if (result is AppResult.Success) repository.ensureSchedule(locationId, tomorrow)
        }
    }

    fun retry() {
        retry.value++
    }

    fun togglePrayed(prayer: Prayer) {
        val ready = state.value as? PrayerUiState.Ready ?: return
        if (!ready.canMark(prayer)) return
        viewModelScope.launch {
            repository.setPrayed(ready.schedule.date, prayer, prayed = prayer !in ready.prayed)
        }
    }

    /**
     * Nyalakan atau matikan pengingat [prayer]. Saat menyalakan, UI sudah meminta izin notifikasi;
     * [notificationsAllowed] adalah hasilnya.
     */
    fun setReminder(prayer: Prayer, enabled: Boolean, notificationsAllowed: Boolean = true) {
        notificationDenied.value = enabled && !notificationsAllowed
        if (enabled && !notificationsAllowed) return
        viewModelScope.launch { repository.setReminder(prayer, enabled) }
    }

    fun dismissNotificationDenied() {
        notificationDenied.value = false
    }

    fun openExactAlarmSettings() {
        scheduler.openExactAlarmSettings()
    }

    private data class ReminderState(val enabled: Set<Prayer>, val notificationDenied: Boolean)

    private companion object {
        const val TICK_MS = 15_000L
    }
}
