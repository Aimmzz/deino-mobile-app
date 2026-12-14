package com.deino.core.quran.domain

import kotlin.time.TimeMark

/** Angka tetap mushaf standar (Kemenag). */
object QuranTotals {
    const val SURAHS = 114
    const val AYAHS = 6236
}

/** Progres unduhan, dihitung dari isi database sehingga tetap benar setelah aplikasi ditutup. */
data class QuranDownloadProgress(
    val downloadedSurahs: Int,
    val savedAyahs: Int,
    val storedBytes: Long,
    /** Surah yang sedang (atau berikutnya) diunduh. */
    val currentSurahNumber: Int?,
    val currentSurahName: String?,
    val totalSurahs: Int = QuranTotals.SURAHS,
    val totalAyahs: Int = QuranTotals.AYAHS,
) {
    val fraction: Float get() = (savedAyahs.toFloat() / totalAyahs).coerceIn(0f, 1f)
    val percent: Int get() = (fraction * 100).toInt()
    val isComplete: Boolean get() = downloadedSurahs >= totalSurahs
}

sealed interface QuranDownloadState {
    val progress: QuranDownloadProgress

    data class Downloading(override val progress: QuranDownloadProgress) : QuranDownloadState

    /** Kena 429. Unduhan lanjut sendiri saat [resumeAt] lewat. */
    data class RateLimited(
        override val progress: QuranDownloadProgress,
        val resumeAt: TimeMark,
    ) : QuranDownloadState

    data class Offline(override val progress: QuranDownloadProgress) : QuranDownloadState

    /** Server error berulang. Dijadwalkan ulang otomatis, atau lewat "Coba lagi". */
    data class Failed(override val progress: QuranDownloadProgress) : QuranDownloadState

    data class Completed(override val progress: QuranDownloadProgress) : QuranDownloadState
}
