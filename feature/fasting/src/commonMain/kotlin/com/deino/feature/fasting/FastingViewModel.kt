package com.deino.feature.fasting

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.deino.core.prayer.domain.DaySchedule
import com.deino.core.prayer.domain.Prayer
import com.deino.core.prayer.domain.PrayerRepository
import com.deino.core.target.domain.IbadahKind
import com.deino.core.target.domain.TargetRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock

data class FastingTimes(val imsak: LocalTime, val subuh: LocalTime, val maghrib: LocalTime)

data class FastingUiState(
    val title: String = "",
    val dayLabel: String = "",
    val isToday: Boolean = false,
    /** Null bila lokasi belum dipilih atau jadwal belum terunduh. */
    val times: FastingTimes? = null,
    val hasLocation: Boolean = true,
    val meal: Meal = Meal.Sahur,
    val pick: Menu? = null,
    val alternatives: List<Menu> = emptyList(),
    val fastedToday: Boolean = false,
)

@OptIn(ExperimentalCoroutinesApi::class)
class FastingViewModel(
    private val prayers: PrayerRepository,
    private val targets: TargetRepository,
    private val clock: Clock = Clock.System,
) : ViewModel() {
    private val meal = MutableStateFlow<Meal?>(null)
    private val shift = MutableStateFlow(0)

    private fun now(): LocalDateTime = clock.now().toLocalDateTime(TimeZone.currentSystemDefault())

    private data class Day(val date: LocalDate, val schedule: DaySchedule?, val hasLocation: Boolean)

    private val day: Flow<Day> = prayers.location.flatMapLatest { location ->
        val now = now()
        if (location == null) return@flatMapLatest flowOf(Day(nextSeninKamis(now, null), null, false))
        prayers.schedule(location.id, now.date).flatMapLatest { today ->
            val date = nextSeninKamis(now, today?.timeOf(Prayer.Maghrib))
            viewModelScope.launch { prayers.ensureSchedule(location.id, date) }
            prayers.schedule(location.id, date)
        }.combine(flowOf(location)) { schedule, _ ->
            Day(schedule?.date ?: nextSeninKamis(now, null), schedule, true)
        }.onStart { viewModelScope.launch { prayers.ensureSchedule(location.id, now.date) } }
    }

    val state: StateFlow<FastingUiState> = combine(day, meal, shift, targets.todayLog) { day, chosenMeal, shift, log ->
        val now = now()
        val isToday = day.date == now.date
        val times = day.schedule?.let { FastingTimes(it.imsak, it.timeOf(Prayer.Subuh), it.timeOf(Prayer.Maghrib)) }
        // Saat hari puasa sudah lewat imsak, yang relevan adalah menu berbuka.
        val defaultMeal = if (isToday && (times == null || now.time >= times.imsak)) Meal.Buka else Meal.Sahur
        val currentMeal = chosenMeal ?: defaultMeal
        val menus = FastingMenus.of(currentMeal)
        val index = pickIndex(day.date, menus.size, shift)
        FastingUiState(
            title = if (day.date.dayOfWeek == DayOfWeek.MONDAY) "Puasa Senin" else "Puasa Kamis",
            dayLabel = dayLabel(day.date, now.date),
            isToday = isToday,
            times = times,
            hasLocation = day.hasLocation,
            meal = currentMeal,
            pick = menus[index],
            alternatives = (1..2).map { menus[(index + it) % menus.size] },
            fastedToday = IbadahKind.Puasa in log.ibadah,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), FastingUiState())

    fun selectMeal(value: Meal) {
        meal.value = value
        shift.value = 0
    }

    fun nextMenu() {
        shift.value += 1
    }

    /** Pilih alternatif sebagai pilihan utama. */
    fun choose(offset: Int) {
        shift.value += offset
    }

    fun logFastToday() {
        viewModelScope.launch { targets.logToday(IbadahKind.Puasa) }
    }
}
