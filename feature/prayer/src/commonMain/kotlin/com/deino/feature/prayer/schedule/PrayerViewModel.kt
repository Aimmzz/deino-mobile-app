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
    ) : PrayerUiState {
        fun canMark(prayer: Prayer): Boolean = schedule.hasStarted(prayer, now)
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class PrayerViewModel(
    private val repository: PrayerRepository,
    private val clock: Clock = Clock.System,
) : ViewModel() {

    private val retry = MutableStateFlow(0)
    private val fetchError = MutableStateFlow<AppError?>(null)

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
                fetchError,
            ) { schedule, tomorrowSchedule, prayed, time, error ->
                when {
                    schedule != null -> PrayerUiState.Ready(
                        location = location,
                        now = time,
                        schedule = schedule,
                        upcoming = schedule.upcoming(time, tomorrowSchedule),
                        prayed = prayed,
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

    private companion object {
        const val TICK_MS = 15_000L
    }
}
