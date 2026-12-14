package com.deino.core.quran.download

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.deino.core.quran.data.download.QuranDownloadScheduler
import java.util.concurrent.TimeUnit

internal class WorkManagerQuranDownloadScheduler(context: Context) : QuranDownloadScheduler {
    private val workManager = WorkManager.getInstance(context)

    override fun schedule() = enqueue(ExistingWorkPolicy.KEEP)

    override fun retryNow() = enqueue(ExistingWorkPolicy.REPLACE)

    private fun enqueue(policy: ExistingWorkPolicy) {
        val request = OneTimeWorkRequestBuilder<QuranDownloadWorker>()
            .setConstraints(
                Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build(),
            )
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
            .build()
        workManager.enqueueUniqueWork(WORK_NAME, policy, request)
    }

    private companion object {
        const val WORK_NAME = "quran-download"
    }
}
