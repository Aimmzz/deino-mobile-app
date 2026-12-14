package com.deino.feature.doa.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.deino.core.doa.domain.Doa
import com.deino.core.doa.domain.DoaCategory
import com.deino.core.doa.domain.DoaRepository
import com.deino.core.doa.domain.DoaSyncState
import com.deino.core.doa.domain.DzikirSet
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock

/** Filter chip: semua, favorit, atau satu kategori. */
sealed interface DoaFilter {
    data object All : DoaFilter
    data object Favorites : DoaFilter
    data class Category(val category: DoaCategory) : DoaFilter
}

data class DoaListUiState(
    val query: String = "",
    val filter: DoaFilter = DoaFilter.All,
    val doas: List<Doa> = emptyList(),
    /** True bila database doa masih kosong (belum pernah diunduh). */
    val isEmptyStore: Boolean = true,
    val sync: DoaSyncState = DoaSyncState.Idle,
    val suggestedDzikir: DzikirSet = DzikirSet.AfterPrayer,
)

class DoaListViewModel(private val repository: DoaRepository) : ViewModel() {
    private val query = MutableStateFlow("")
    private val filter = MutableStateFlow<DoaFilter>(DoaFilter.All)

    val state: StateFlow<DoaListUiState> = combine(repository.doas, query, filter, repository.syncState) { all, q, f, sync ->
        DoaListUiState(
            query = q,
            filter = f,
            doas = all.filter { it.matches(f) && it.matches(q) },
            isEmptyStore = all.isEmpty(),
            sync = sync,
            suggestedDzikir = DzikirSet.suggestedAt(Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).hour),
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DoaListUiState())

    init {
        retry()
    }

    fun retry() {
        viewModelScope.launch { repository.ensureDownloaded() }
    }

    fun setQuery(value: String) {
        query.value = value
    }

    fun setFilter(value: DoaFilter) {
        filter.value = value
    }

    fun toggleFavorite(doa: Doa) {
        viewModelScope.launch { repository.setFavorite(doa.id, !doa.isFavorite) }
    }
}

private fun Doa.matches(filter: DoaFilter): Boolean = when (filter) {
    DoaFilter.All -> true
    DoaFilter.Favorites -> isFavorite
    is DoaFilter.Category -> category == filter.category
}

private fun Doa.matches(query: String): Boolean {
    val words = query.trim().lowercase().split(' ').filter { it.isNotBlank() }
    if (words.isEmpty()) return true
    val haystack = "$name $group $translation $latin".lowercase()
    return words.all { it in haystack }
}
