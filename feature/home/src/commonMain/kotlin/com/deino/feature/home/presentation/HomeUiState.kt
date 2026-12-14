package com.deino.feature.home.presentation

import com.deino.core.quran.domain.QuranDownloadState

data class HomeUiState(
    val greeting: String = "Assalamu'alaikum!",
    val tapCount: Int = 0,
    /** Banner unduhan tampil selama data Al-Qur'an belum lengkap. */
    val quranDownload: QuranDownloadState? = null,
)

sealed interface HomeAction {
    data object OnStartClick : HomeAction
}
