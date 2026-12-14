package com.deino.core.quran.data.download

/**
 * Menjalankan [QuranDownloader] di luar layar: WorkManager di Android,
 * coroutine aplikasi di iOS (BGTaskScheduler menyusul saat build di Mac).
 */
interface QuranDownloadScheduler {
    /** Mulai atau lanjutkan unduhan. Aman dipanggil berkali-kali. */
    fun schedule()

    /** Batalkan jadwal ulang yang sedang menunggu dan coba sekarang juga. */
    fun retryNow()
}
