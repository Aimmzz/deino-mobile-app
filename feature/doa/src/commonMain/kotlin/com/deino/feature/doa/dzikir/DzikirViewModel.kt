package com.deino.feature.doa.dzikir

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.deino.core.doa.domain.DzikirItem
import com.deino.core.doa.domain.DzikirSet
import com.deino.core.target.domain.IbadahKind
import com.deino.core.target.domain.TargetRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DzikirUiState(
    val set: DzikirSet,
    val items: List<DzikirItem> = set.items,
    val index: Int = 0,
    val count: Int = 0,
    val finished: Boolean = false,
    /** Bacaan yang dihitung sampai tuntas (bukan dilewati). */
    val completedReadings: Int = 0,
    /** Dzikir pagi selesai dan baru saja dicatat di tab Target. */
    val loggedToTarget: Boolean = false,
) {
    val current: DzikirItem? get() = items.getOrNull(index)
}

/** Penghitung dzikir: ketuk untuk menambah; saat jumlahnya tercapai pindah ke bacaan berikutnya. */
class DzikirViewModel(set: DzikirSet, private val targets: TargetRepository) : ViewModel() {
    private val _state = MutableStateFlow(DzikirUiState(set))
    val state: StateFlow<DzikirUiState> = _state.asStateFlow()

    /** Mengembalikan true bila ketukan ini menuntaskan bacaan sekarang. */
    fun tap(): Boolean {
        val state = _state.value
        val item = state.current ?: return false
        if (state.finished) return false
        val next = state.count + 1
        val completed = next >= item.count
        if (completed) {
            _state.update { it.copy(completedReadings = it.completedReadings + 1) }
            advance()
        } else {
            _state.update { it.copy(count = next) }
        }
        return completed
    }

    fun skip() = advance()

    fun restart() {
        _state.update { it.copy(index = 0, count = 0, finished = false, completedReadings = 0) }
    }

    private fun advance() {
        val state = _state.value
        if (state.index + 1 < state.items.size) {
            _state.update { it.copy(index = it.index + 1, count = 0) }
            return
        }
        _state.update { it.copy(count = 0, finished = true) }
        // Dicatat di Target bila setidaknya separuh bacaan benar-benar dihitung, bukan sekadar dilewati.
        if (state.set == DzikirSet.Morning && _state.value.completedReadings * 2 >= state.items.size) {
            viewModelScope.launch {
                val logged = targets.logToday(IbadahKind.DzikirPagi)
                _state.update { it.copy(loggedToTarget = logged) }
            }
        }
    }
}
