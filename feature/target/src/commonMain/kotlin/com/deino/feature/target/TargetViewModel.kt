package com.deino.feature.target

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.deino.core.prayer.domain.Prayer
import com.deino.core.prayer.domain.PrayerRepository
import com.deino.core.prayer.domain.hasStarted
import com.deino.core.target.domain.DayLog
import com.deino.core.target.domain.IbadahKind
import com.deino.core.target.domain.TargetKind
import com.deino.core.target.domain.TargetRepository
import com.deino.core.target.domain.TargetSummary
import com.deino.core.target.domain.XpRules
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock

/** Isi lembar "Catat ibadah hari ini" yang sedang diubah. */
data class LogDraft(
    val saved: DayLog,
    val prayers: Set<Prayer>,
    val ibadah: Set<IbadahKind>,
    /** Sholat yang waktunya sudah masuk dan boleh dicentang. */
    val markable: Set<Prayer>,
) {
    /** XP yang bertambah (atau berkurang) bila disimpan. */
    val xpChange: Int
        get() = (prayers.size - saved.prayers.size) * XpRules.PRAYER +
            IbadahKind.entries.sumOf { kind ->
                when {
                    kind in ibadah && kind !in saved.ibadah -> XpRules.of(kind)
                    kind !in ibadah && kind in saved.ibadah -> -XpRules.of(kind)
                    else -> 0
                }
            }
}

class TargetViewModel(
    private val repository: TargetRepository,
    private val prayerRepository: PrayerRepository,
) : ViewModel() {

    val summary: StateFlow<TargetSummary?> =
        repository.summary.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private val _draft = MutableStateFlow<LogDraft?>(null)

    /** Null bila lembar catatan tertutup. */
    val draft: StateFlow<LogDraft?> = _draft.asStateFlow()

    fun openLog() {
        viewModelScope.launch {
            val saved = repository.todayLog.first()
            _draft.value = LogDraft(saved, saved.prayers, saved.ibadah, markablePrayers())
        }
    }

    fun togglePrayer(prayer: Prayer) {
        _draft.update { draft ->
            if (draft == null || prayer !in draft.markable) return@update draft
            draft.copy(prayers = if (prayer in draft.prayers) draft.prayers - prayer else draft.prayers + prayer)
        }
    }

    fun toggleIbadah(kind: IbadahKind) {
        _draft.update { draft ->
            draft?.copy(ibadah = if (kind in draft.ibadah) draft.ibadah - kind else draft.ibadah + kind)
        }
    }

    fun saveLog() {
        val draft = _draft.value ?: return
        _draft.value = null
        viewModelScope.launch { repository.saveDay(repository.today(), draft.saved, draft.prayers, draft.ibadah) }
    }

    fun closeLog() {
        _draft.value = null
    }

    fun addTarget(kind: TargetKind, goal: Int) {
        viewModelScope.launch { repository.addTarget(kind, goal) }
    }

    fun deleteTarget(id: Long) {
        viewModelScope.launch { repository.deleteTarget(id) }
    }

    /** Tanpa lokasi jadwal tidak diketahui, jadi semua sholat boleh dicentang. */
    private suspend fun markablePrayers(): Set<Prayer> {
        val location = prayerRepository.location.first() ?: return Prayer.entries.toSet()
        val today = repository.today()
        val schedule = prayerRepository.schedule(location.id, today).first() ?: return Prayer.entries.toSet()
        val now = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
        return Prayer.entries.filter { schedule.hasStarted(it, now) }.toSet()
    }
}
