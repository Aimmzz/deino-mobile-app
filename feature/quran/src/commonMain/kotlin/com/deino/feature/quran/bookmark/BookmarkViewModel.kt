package com.deino.feature.quran.bookmark

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.deino.core.quran.domain.model.BookmarkDetail
import com.deino.core.quran.domain.model.BookmarkLabel
import com.deino.core.quran.domain.model.LastRead
import com.deino.core.quran.domain.reading.BookmarkRepository
import com.deino.core.quran.domain.reading.LastReadRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class BookmarkUiState(
    val loading: Boolean = true,
    val lastRead: LastRead? = null,
    val labels: List<BookmarkLabel> = emptyList(),
    /** `null` = Semua. */
    val selectedLabelId: Long? = null,
    val bookmarks: List<BookmarkDetail> = emptyList(),
)

class BookmarkViewModel(
    private val bookmarkRepository: BookmarkRepository,
    lastReadRepository: LastReadRepository,
) : ViewModel() {
    private val filter = MutableStateFlow<Long?>(null)

    val state: StateFlow<BookmarkUiState> = combine(
        bookmarkRepository.bookmarks,
        bookmarkRepository.labels,
        lastReadRepository.lastRead,
        filter,
    ) { bookmarks, labels, lastRead, selected ->
        BookmarkUiState(
            loading = false,
            lastRead = lastRead,
            labels = labels,
            selectedLabelId = selected,
            bookmarks = if (selected == null) bookmarks else bookmarks.filter { it.label?.id == selected },
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), BookmarkUiState())

    fun selectLabel(labelId: Long?) {
        filter.value = labelId
    }

    fun remove(bookmark: BookmarkDetail) {
        viewModelScope.launch { bookmarkRepository.remove(bookmark.surahNumber, bookmark.ayahNumber) }
    }
}
