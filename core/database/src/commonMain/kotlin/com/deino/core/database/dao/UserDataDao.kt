package com.deino.core.database.dao

import androidx.room3.Dao
import androidx.room3.Query

/** Penghapusan data pribadi pengguna. Teks Al-Qur'an dan cache jadwal sholat tidak tersentuh. */
@Dao
interface UserDataDao {
    @Query("DELETE FROM tilawah_log")
    suspend fun clearTilawah()

    @Query("DELETE FROM prayer_log")
    suspend fun clearPrayerLogs()

    @Query("DELETE FROM ibadah_log")
    suspend fun clearIbadahLogs()

    @Query("DELETE FROM ibadah_target")
    suspend fun clearTargets()

    @Query("DELETE FROM bookmark")
    suspend fun clearBookmarks()

    @Query("DELETE FROM doa_favorite")
    suspend fun clearDoaFavorites()

    @Query("DELETE FROM bookmark_label")
    suspend fun clearBookmarkLabels()
}
