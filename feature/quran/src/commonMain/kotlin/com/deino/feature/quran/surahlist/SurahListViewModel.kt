package com.deino.feature.quran.surahlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.deino.core.quran.domain.model.LastRead
import com.deino.core.quran.domain.model.Surah
import com.deino.core.quran.domain.reading.LastReadRepository
import com.deino.core.quran.domain.reading.QuranReadingRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class SurahListUiState(
    val loading: Boolean = true,
    val query: String = "",
    val surahs: List<Surah> = emptyList(),
    val lastRead: LastRead? = null,
)

class SurahListViewModel(
    reading: QuranReadingRepository,
    lastReadRepository: LastReadRepository,
) : ViewModel() {
    private val query = MutableStateFlow("")

    val state: StateFlow<SurahListUiState> = combine(reading.surahs, lastReadRepository.lastRead, query) { surahs, lastRead, q ->
        SurahListUiState(
            loading = false,
            query = q,
            surahs = surahs.filter { it.matches(q) },
            lastRead = lastRead,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SurahListUiState())

    fun onQueryChange(value: String) {
        query.value = value
    }
}

/** Cocokkan nomor atau nama latin, mengabaikan tanda hubung dan petik (contoh "alfatihah"). */
internal fun Surah.matches(query: String): Boolean {
    val q = query.normalized()
    if (q.isEmpty()) return true
    return number.toString() == q || nameLatin.normalized().contains(q) || translation.normalized().contains(q)
}

private fun String.normalized(): String = lowercase().filter { it.isLetterOrDigit() }
