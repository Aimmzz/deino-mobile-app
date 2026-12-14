package com.deino.core.quran.download

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.deino.core.quran.data.download.DownloadOutcome
import com.deino.core.quran.data.download.QuranDownloader
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

/** Menjalankan unduhan di latar. Offline/gagal -> retry; WorkManager menunggu jaringan lalu mencoba lagi. */
internal class QuranDownloadWorker(
    context: Context,
    params: WorkerParameters,
) : CoroutineWorker(context, params), KoinComponent {

    private val downloader: QuranDownloader by inject()

    override suspend fun doWork(): Result = when (downloader.download()) {
        DownloadOutcome.Completed, DownloadOutcome.AlreadyRunning -> Result.success()
        DownloadOutcome.Offline, DownloadOutcome.Failed -> Result.retry()
    }
}
