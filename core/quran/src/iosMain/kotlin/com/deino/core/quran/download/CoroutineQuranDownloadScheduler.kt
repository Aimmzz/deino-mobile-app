package com.deino.core.quran.download

import com.deino.core.platform.connectivity.ConnectivityObserver
import com.deino.core.quran.data.download.DownloadOutcome
import com.deino.core.quran.data.download.QuranDownloadScheduler
import com.deino.core.quran.data.download.QuranDownloader
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.seconds

/**
 * iOS: unduhan berjalan selama aplikasi hidup, menunggu online bila perlu.
 * TODO: daftarkan BGProcessingTask (BGTaskScheduler) saat build iOS di Mac.
 */
internal class CoroutineQuranDownloadScheduler(
    private val downloader: QuranDownloader,
    private val connectivity: ConnectivityObserver,
) : QuranDownloadScheduler {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var job: Job? = null

    override fun schedule() {
        if (job?.isActive == true) return
        job = scope.launch {
            while (true) {
                connectivity.isOnline.first { it }
                when (downloader.download()) {
                    DownloadOutcome.Completed, DownloadOutcome.AlreadyRunning -> break
                    DownloadOutcome.Offline -> Unit
                    DownloadOutcome.Failed -> delay(30.seconds)
                }
            }
        }
    }

    override fun retryNow() {
        job?.cancel()
        job = null
        schedule()
    }
}
