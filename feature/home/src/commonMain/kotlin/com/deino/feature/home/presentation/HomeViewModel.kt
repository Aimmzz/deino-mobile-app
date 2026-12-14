package com.deino.feature.home.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.deino.core.quran.domain.QuranDownloadRepository
import com.deino.core.quran.domain.reading.LastReadRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

/** Beranda sementara: sapaan, banner unduhan, dan lanjut baca. Isi Beranda lengkap menyusul. */
class HomeViewModel(
    quranDownload: QuranDownloadRepository,
    lastRead: LastReadRepository,
) : ViewModel() {
    val state: StateFlow<HomeUiState> = combine(quranDownload.state, lastRead.lastRead) { download, last ->
        HomeUiState(quranDownload = download, lastRead = last)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())
}
