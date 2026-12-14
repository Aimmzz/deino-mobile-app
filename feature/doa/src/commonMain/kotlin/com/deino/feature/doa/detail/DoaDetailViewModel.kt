package com.deino.feature.doa.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.deino.core.doa.domain.Doa
import com.deino.core.doa.domain.DoaRepository
import com.deino.core.platform.share.TextSharer
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DoaDetailViewModel(
    private val doaId: Int,
    private val repository: DoaRepository,
    private val sharer: TextSharer,
) : ViewModel() {
    val doa: StateFlow<Doa?> = repository.doa(doaId).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun toggleFavorite() {
        val current = doa.value ?: return
        viewModelScope.launch { repository.setFavorite(current.id, !current.isFavorite) }
    }

    fun share() {
        val current = doa.value ?: return
        sharer.share(
            buildString {
                appendLine(current.name)
                appendLine()
                appendLine(current.arabic)
                appendLine()
                appendLine(current.latin)
                appendLine()
                appendLine("Artinya: ${current.translation}")
                if (current.about.isNotBlank()) {
                    appendLine()
                    append(current.about)
                }
            }.trim(),
        )
    }
}
