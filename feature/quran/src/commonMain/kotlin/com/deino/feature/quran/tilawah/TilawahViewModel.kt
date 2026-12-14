package com.deino.feature.quran.tilawah

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.deino.core.quran.domain.model.LastRead
import com.deino.core.quran.domain.reading.LastReadRepository
import com.deino.core.quran.domain.tilawah.TilawahRepository
import com.deino.core.quran.domain.tilawah.TilawahSummary
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TilawahUiState(
    val summary: TilawahSummary? = null,
    val lastRead: LastRead? = null,
    val isTargetSheetOpen: Boolean = false,
)

sealed interface TilawahAction {
    data object OpenTargetSheet : TilawahAction
    data object DismissTargetSheet : TilawahAction
    data class SaveTarget(val pagesPerWeek: Int) : TilawahAction
    data object StartNewKhatam : TilawahAction
}

/** Tab Quran: progres khatam, target minggu ini, dan lanjut baca. */
class TilawahViewModel(
    private val tilawah: TilawahRepository,
    lastReadRepository: LastReadRepository,
) : ViewModel() {

    private val targetSheetOpen = MutableStateFlow(false)

    val state: StateFlow<TilawahUiState> = combine(
        tilawah.summary,
        lastReadRepository.lastRead,
        targetSheetOpen,
    ) { summary, lastRead, sheetOpen ->
        TilawahUiState(summary = summary, lastRead = lastRead, isTargetSheetOpen = sheetOpen)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), TilawahUiState())

    fun onAction(action: TilawahAction) {
        when (action) {
            TilawahAction.OpenTargetSheet -> targetSheetOpen.value = true
            TilawahAction.DismissTargetSheet -> targetSheetOpen.value = false
            is TilawahAction.SaveTarget -> viewModelScope.launch {
                tilawah.setWeeklyTarget(action.pagesPerWeek)
                targetSheetOpen.update { false }
            }
            TilawahAction.StartNewKhatam -> viewModelScope.launch { tilawah.startNewKhatam() }
        }
    }
}
