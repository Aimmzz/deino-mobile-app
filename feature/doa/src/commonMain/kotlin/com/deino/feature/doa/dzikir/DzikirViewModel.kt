package com.deino.feature.doa.dzikir

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.deino.core.doa.domain.DoaRepository
import com.deino.core.doa.domain.DzikirItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DzikirUiState(
    val items: List<DzikirItem> = emptyList(),
    val index: Int = 0,
    val count: Int = 0,
    val finished: Boolean = false,
) {
    val current: DzikirItem? get() = items.getOrNull(index)
}

/** Penghitung dzikir: ketuk untuk menambah; saat jumlahnya tercapai pindah ke bacaan berikutnya. */
class DzikirViewModel(private val repository: DoaRepository) : ViewModel() {
    private val _state = MutableStateFlow(DzikirUiState())
    val state: StateFlow<DzikirUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch { _state.update { it.copy(items = repository.afterPrayerDzikir()) } }
    }

    /** Mengembalikan true bila ketukan ini menuntaskan bacaan sekarang. */
    fun tap(): Boolean {
        var completed = false
        _state.update { state ->
            val item = state.current ?: return@update state
            if (state.finished) return@update state
            val next = state.count + 1
            if (next >= item.count) {
                completed = true
                state.advanced()
            } else {
                state.copy(count = next)
            }
        }
        return completed
    }

    fun skip() {
        _state.update { it.advanced() }
    }

    fun restart() {
        _state.update { it.copy(index = 0, count = 0, finished = false) }
    }

    private fun DzikirUiState.advanced(): DzikirUiState =
        if (index + 1 >= items.size) copy(count = 0, finished = true) else copy(index = index + 1, count = 0)
}
