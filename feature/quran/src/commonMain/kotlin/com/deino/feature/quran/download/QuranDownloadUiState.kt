package com.deino.feature.quran.download

import com.deino.core.quran.domain.QuranDownloadState

data class QuranDownloadUiState(
    /** `null` selama status pertama belum terbaca dari database. */
    val download: QuranDownloadState? = null,
    /** Hitung mundur saat kena batas kuota (429). */
    val secondsUntilResume: Int = 0,
)

sealed interface QuranDownloadAction {
    data object ContinueInBackground : QuranDownloadAction
    data object Retry : QuranDownloadAction
    data object UseExistingData : QuranDownloadAction
    data object StartUsingApp : QuranDownloadAction
}

sealed interface QuranDownloadEffect {
    /** Tutup layar unduh dan masuk ke Beranda. */
    data object Finish : QuranDownloadEffect
}
