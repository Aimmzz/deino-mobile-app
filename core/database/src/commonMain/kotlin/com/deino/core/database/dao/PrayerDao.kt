package com.deino.core.database.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Upsert
import com.deino.core.database.entity.PrayerLogEntity
import com.deino.core.database.entity.PrayerScheduleEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PrayerDao {
    @Query("SELECT * FROM prayer_schedule WHERE locationId = :locationId AND epochDay = :epochDay")
    fun observeSchedule(locationId: String, epochDay: Long): Flow<PrayerScheduleEntity?>

    @Query("SELECT COUNT(*) FROM prayer_schedule WHERE locationId = :locationId AND epochDay = :epochDay")
    suspend fun countSchedule(locationId: String, epochDay: Long): Int

    @Upsert
    suspend fun upsertSchedules(schedules: List<PrayerScheduleEntity>)

    /** Jadwal lama tidak dibutuhkan lagi; yang tersisa cukup untuk offline. */
    @Query("DELETE FROM prayer_schedule WHERE epochDay < :beforeEpochDay OR locationId != :keepLocationId")
    suspend fun deleteSchedulesOtherThan(keepLocationId: String, beforeEpochDay: Long)

    @Query("SELECT prayer FROM prayer_log WHERE epochDay = :epochDay")
    fun observeLoggedPrayers(epochDay: Long): Flow<List<String>>

    @Query("SELECT * FROM prayer_log ORDER BY epochDay")
    fun observeAllLogs(): Flow<List<PrayerLogEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertLog(log: PrayerLogEntity)

    @Query("DELETE FROM prayer_log WHERE epochDay = :epochDay AND prayer = :prayer")
    suspend fun deleteLog(epochDay: Long, prayer: String)
}
