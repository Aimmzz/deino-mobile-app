package com.deino.feature.home.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.deino.core.quran.domain.QuranDownloadRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

/** Beranda sementara: sapaan + banner unduhan Al-Qur'an. Isi Beranda lengkap menyusul. */
class HomeViewModel(quranDownload: QuranDownloadRepository) : ViewModel() {
    private val tapCount = MutableStateFlow(0)

    val state: StateFlow<HomeUiState> = combine(tapCount, quranDownload.state) { taps, download ->
        HomeUiState(tapCount = taps, quranDownload = download)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())

    fun onAction(action: HomeAction) {
        when (action) {
            HomeAction.OnStartClick -> tapCount.update { it + 1 }
        }
    }
}
