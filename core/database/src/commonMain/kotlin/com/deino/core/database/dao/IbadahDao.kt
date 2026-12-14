package com.deino.core.database.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import com.deino.core.database.entity.IbadahLogEntity
import com.deino.core.database.entity.IbadahTargetEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface IbadahDao {
    @Query("SELECT * FROM ibadah_log ORDER BY epochDay")
    fun observeLogs(): Flow<List<IbadahLogEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertLog(log: IbadahLogEntity)

    @Query("DELETE FROM ibadah_log WHERE epochDay = :epochDay AND kind = :kind")
    suspend fun deleteLog(epochDay: Long, kind: String)

    @Query("SELECT * FROM ibadah_target ORDER BY createdAtEpochMillis")
    fun observeTargets(): Flow<List<IbadahTargetEntity>>

    @Insert
    suspend fun insertTarget(target: IbadahTargetEntity): Long

    @Query("DELETE FROM ibadah_target WHERE kind = :kind")
    suspend fun deleteTargetsOfKind(kind: String)

    @Query("DELETE FROM ibadah_target WHERE id = :id")
    suspend fun deleteTarget(id: Long)
}
