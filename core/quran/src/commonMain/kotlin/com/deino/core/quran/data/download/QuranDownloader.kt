package com.deino.core.quran.data.download

import co.touchlab.kermit.Logger
import com.deino.core.common.result.AppError
import com.deino.core.common.result.AppResult
import com.deino.core.database.dao.QuranDao
import com.deino.core.database.entity.AyahEntity
import com.deino.core.database.entity.SurahEntity
import com.deino.core.quran.data.remote.QuranApi
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds
import kotlin.time.TimeMark
import kotlin.time.TimeSource

/** Keadaan mesin unduh saat berjalan (bukan progres; progres dibaca dari database). */
sealed interface DownloaderStatus {
    data object Idle : DownloaderStatus
    data class Running(val surahNumber: Int?, val surahName: String?) : DownloaderStatus
    data class RateLimited(val surahNumber: Int?, val resumeAt: TimeMark) : DownloaderStatus
    data object Offline : DownloaderStatus
    data class Failed(val error: AppError) : DownloaderStatus
    data object Completed : DownloaderStatus
}

enum class DownloadOutcome { Completed, Offline, Failed, AlreadyRunning }

/**
 * Mengunduh teks Arab + terjemah seluruh Al-Qur'an ke Room, surah demi surah.
 *
 * - Satu surah disimpan dalam satu transaksi, jadi bisa dilanjutkan dari surah yang belum selesai.
 * - HTTP 429: menunggu sesuai Retry-After (atau [defaultRetryAfter]) lalu lanjut sendiri.
 * - Ada jeda [requestSpacing] antar permintaan supaya tidak cepat kena batas kuota.
 * - Offline: berhenti dengan [DownloadOutcome.Offline]; pemanggil yang menjadwalkan ulang.
 */
class QuranDownloader internal constructor(
    private val api: QuranApi,
    private val dao: QuranDao,
    private val requestSpacing: Duration = 600.milliseconds,
    private val defaultRetryAfter: Duration = 30.seconds,
    private val maxServerRetries: Int = 3,
    private val timeSource: TimeSource = TimeSource.Monotonic,
) {
    private val mutex = Mutex()
    private val log = Logger.withTag("QuranDownloader")

    private val _status = MutableStateFlow<DownloaderStatus>(DownloaderStatus.Idle)
    val status: StateFlow<DownloaderStatus> = _status.asStateFlow()

    suspend fun download(): DownloadOutcome {
        if (!mutex.tryLock()) return DownloadOutcome.AlreadyRunning
        return try {
            val outcome = runDownload()
            _status.value = when (outcome) {
                DownloadOutcome.Completed -> DownloaderStatus.Completed
                else -> _status.value
            }
            outcome
        } catch (e: CancellationException) {
            _status.value = DownloaderStatus.Idle
            throw e
        } finally {
            mutex.unlock()
        }
    }

    private suspend fun runDownload(): DownloadOutcome {
        _status.value = DownloaderStatus.Running(null, null)

        if (dao.countSurahs() == 0) {
            val surahs = when (val result = request(null, null) { api.getSurahs() }) {
                is AppResult.Failure -> return result.error.toOutcome()
                is AppResult.Success -> result.data
            }
            dao.insertSurahsIfAbsent(
                surahs.map {
                    SurahEntity(
                        number = it.number,
                        nameLatin = it.nameLatin,
                        nameArabic = it.nameArabic.orEmpty(),
                        translation = it.translation,
                        revelation = it.revelation,
                        ayahCount = it.numberOfAyahs,
                    )
                },
            )
        }

        for (surah in dao.getPendingSurahs()) {
            _status.value = DownloaderStatus.Running(surah.number, surah.nameLatin)
            val ayahs = mutableListOf<AyahEntity>()
            var nameArabic = surah.nameArabic
            var page = 1
            while (true) {
                val result = request(surah.number, surah.nameLatin) { api.getSurahPage(surah.number, page) }
                val data = when (result) {
                    is AppResult.Failure -> return result.error.toOutcome()
                    is AppResult.Success -> result.data
                }
                data.detail.nameArabic?.let { nameArabic = it }
                ayahs += data.detail.ayahs.map {
                    AyahEntity(
                        surahNumber = it.surahNumber,
                        ayahNumber = it.ayahNumber,
                        textArabic = it.arab,
                        translation = it.translation,
                        page = it.meta.page,
                        juz = it.meta.juz,
                    )
                }
                val expected = maxOf(surah.ayahCount, data.totalAyahs)
                if (data.detail.ayahs.isEmpty() || ayahs.size >= expected) break
                page++
            }
            dao.saveSurah(surah.number, nameArabic, ayahs)
            log.d { "Surah ${surah.number} tersimpan (${ayahs.size} ayat)" }
        }
        return DownloadOutcome.Completed
    }

    /** Menjalankan satu permintaan dengan jeda, menunggu 429, dan mencoba ulang error server. */
    private suspend fun <T> request(
        surahNumber: Int?,
        surahName: String?,
        call: suspend () -> AppResult<T>,
    ): AppResult<T> {
        var serverAttempts = 0
        while (true) {
            val result = call()
            delay(requestSpacing)
            if (result !is AppResult.Failure) return result

            when (val error = result.error) {
                is AppError.RateLimited -> {
                    val wait = error.retryAfterSeconds?.seconds ?: defaultRetryAfter
                    log.i { "Kena batas kuota, lanjut dalam $wait" }
                    _status.value = DownloaderStatus.RateLimited(surahNumber, timeSource.markNow() + wait)
                    delay(wait)
                    _status.value = DownloaderStatus.Running(surahNumber, surahName)
                }
                is AppError.Server, AppError.Serialization, is AppError.Unknown -> {
                    serverAttempts++
                    if (serverAttempts > maxServerRetries) return result
                    delay((1 shl serverAttempts).seconds)
                }
                else -> return result
            }
        }
    }

    private fun AppError.toOutcome(): DownloadOutcome = if (this == AppError.Offline) {
        _status.value = DownloaderStatus.Offline
        DownloadOutcome.Offline
    } else {
        log.w { "Unduhan gagal: $this" }
        _status.value = DownloaderStatus.Failed(this)
        DownloadOutcome.Failed
    }
}
