package com.deino.feature.home.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.deino.core.common.result.AppError
import com.deino.core.common.result.AppResult
import com.deino.core.datastore.AppSettingsRepository
import com.deino.core.prayer.domain.Prayer
import com.deino.core.prayer.domain.PrayerRepository
import com.deino.core.prayer.domain.upcoming
import com.deino.core.quran.domain.QuranDownloadRepository
import com.deino.core.quran.domain.reading.LastReadRepository
import com.deino.core.quran.domain.tilawah.TilawahRepository
import com.deino.core.target.domain.TargetRepository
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

/** Beranda sesuai Figma: sapaan, streak + XP, sholat berikutnya, sholat hari ini, dan tilawah minggu ini. */
@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModel(
    settings: AppSettingsRepository,
    quranDownload: QuranDownloadRepository,
    lastRead: LastReadRepository,
    tilawah: TilawahRepository,
    target: TargetRepository,
    private val prayers: PrayerRepository,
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

    private val prayerState: Flow<HomePrayerState> = combine(
        prayers.location,
        now.map { it.date }.distinctUntilChanged(),
        retry,
    ) { location, today, _ -> location to today }
        .flatMapLatest { (location, today) ->
            if (location == null) return@flatMapLatest flowOf(HomePrayerState.NoLocation)
            val tomorrow = LocalDate.fromEpochDays(today.toEpochDays() + 1)
            combine(
                prayers.schedule(location.id, today),
                prayers.schedule(location.id, tomorrow),
                prayers.prayedOn(today),
                now,
                fetchError,
            ) { schedule, tomorrowSchedule, prayed, time, error ->
                when {
                    schedule != null -> HomePrayerState.Ready(
                        locationName = location.name,
                        now = time,
                        schedule = schedule,
                        upcoming = schedule.upcoming(time, tomorrowSchedule),
                        prayed = prayed,
                    )
                    error != null -> HomePrayerState.Unavailable(location.name, offline = error == AppError.Offline)
                    else -> HomePrayerState.Loading
                }
            }.onStart { fetch(location.id, today, tomorrow) }
        }

    private val tilawahState = combine(lastRead.lastRead, tilawah.summary) { last, summary ->
        Triple(last, summary.week.pagesRead, summary.week.target)
    }

    val state: StateFlow<HomeUiState> = combine(
        settings.userName,
        target.summary.map { it.streakDays to it.xp }.distinctUntilChanged(),
        quranDownload.state,
        prayerState,
        tilawahState,
    ) { name, (streak, xp), download, prayer, (last, pagesRead, pageTarget) ->
        HomeUiState(
            userName = name?.takeIf { it.isNotBlank() },
            streakDays = streak,
            xp = xp,
            quranDownload = download,
            prayer = prayer,
            lastRead = last,
            weekPagesRead = pagesRead,
            weekPageTarget = pageTarget,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())

    private fun fetch(locationId: String, today: LocalDate, tomorrow: LocalDate) {
        viewModelScope.launch {
            fetchError.value = null
            val result = prayers.ensureSchedule(locationId, today)
            fetchError.value = (result as? AppResult.Failure)?.error
            if (result is AppResult.Success) prayers.ensureSchedule(locationId, tomorrow)
        }
    }

    fun retry() {
        retry.value++
    }

    /** Ketuk lingkaran sholat untuk menandai (atau membatalkan) sholat yang waktunya sudah masuk. */
    fun togglePrayed(prayer: Prayer) {
        val ready = state.value.prayer as? HomePrayerState.Ready ?: return
        if (!ready.canMark(prayer)) return
        viewModelScope.launch {
            prayers.setPrayed(ready.schedule.date, prayer, prayed = prayer !in ready.prayed)
        }
    }

    private companion object {
        const val TICK_MS = 15_000L
    }
}
