package com.deino.core.quran.domain

import com.deino.core.database.dao.QuranDao
import com.deino.core.platform.connectivity.ConnectivityObserver
import com.deino.core.quran.data.download.DownloaderStatus
import com.deino.core.quran.data.download.QuranDownloadScheduler
import com.deino.core.quran.data.download.QuranDownloader
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

/** Pintu masuk fitur untuk unduhan data Al-Qur'an (dipakai layar unduh dan banner Beranda). */
class QuranDownloadRepository internal constructor(
    private val dao: QuranDao,
    private val downloader: QuranDownloader,
    private val connectivity: ConnectivityObserver,
    private val scheduler: QuranDownloadScheduler,
) {
    val state: Flow<QuranDownloadState> = combine(
        dao.observeStorageSummary(),
        downloader.status,
        connectivity.isOnline,
    ) { summary, status, online ->
        val running = status as? DownloaderStatus.Running
        val currentNumber = running?.surahNumber
            ?: (status as? DownloaderStatus.RateLimited)?.surahNumber
            ?: (summary.downloadedSurahCount + 1).takeIf { it <= QuranTotals.SURAHS }
        val progress = QuranDownloadProgress(
            downloadedSurahs = summary.downloadedSurahCount,
            savedAyahs = summary.savedAyahCount,
            storedBytes = summary.storedTextBytes,
            currentSurahNumber = currentNumber,
            currentSurahName = running?.surahName,
        )
        when {
            progress.isComplete -> QuranDownloadState.Completed(progress)
            status is DownloaderStatus.RateLimited -> QuranDownloadState.RateLimited(progress, status.resumeAt)
            !online -> QuranDownloadState.Offline(progress)
            status is DownloaderStatus.Failed -> QuranDownloadState.Failed(progress)
            else -> QuranDownloadState.Downloading(progress)
        }
    }.distinctUntilChanged()

    val isComplete: Flow<Boolean> = state.map { it is QuranDownloadState.Completed }.distinctUntilChanged()

    suspend fun isCompleteNow(): Boolean = isComplete.first()

    fun start() = scheduler.schedule()

    fun retryNow() = scheduler.retryNow()
}
