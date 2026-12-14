package com.deino.core.database.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import com.deino.core.database.entity.TilawahLogEntity
import kotlinx.coroutines.flow.Flow

data class DayPages(val epochDay: Long, val pages: Int)

@Dao
interface TilawahDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(log: TilawahLogEntity)

    /** Jumlah halaman per hari, untuk streak dan target mingguan. */
    @Query("SELECT epochDay, COUNT(*) AS pages FROM tilawah_log GROUP BY epochDay ORDER BY epochDay")
    fun observePagesPerDay(): Flow<List<DayPages>>

    /** Halaman berbeda yang sudah dibaca sejak hari tertentu, untuk progres khatam. */
    @Query("SELECT DISTINCT page FROM tilawah_log WHERE epochDay >= :fromEpochDay")
    fun observeDistinctPagesSince(fromEpochDay: Long): Flow<List<Int>>

    @Query("SELECT COUNT(DISTINCT page) FROM tilawah_log")
    fun observeDistinctPageCount(): Flow<Int>

    @Query("SELECT MIN(epochDay) FROM tilawah_log WHERE epochDay >= :fromEpochDay")
    fun observeFirstDaySince(fromEpochDay: Long): Flow<Long?>
}
