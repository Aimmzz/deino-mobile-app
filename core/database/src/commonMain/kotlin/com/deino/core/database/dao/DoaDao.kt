package com.deino.core.database.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import com.deino.core.database.entity.DoaEntity
import com.deino.core.database.entity.DoaFavoriteEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DoaDao {
    @Query("SELECT * FROM doa ORDER BY id")
    fun observeAll(): Flow<List<DoaEntity>>

    @Query("SELECT * FROM doa WHERE id = :id")
    fun observe(id: Int): Flow<DoaEntity?>

    @Query("SELECT COUNT(*) FROM doa")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(doas: List<DoaEntity>)

    @Query("SELECT doaId FROM doa_favorite")
    fun observeFavoriteIds(): Flow<List<Int>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorite(favorite: DoaFavoriteEntity)

    @Query("DELETE FROM doa_favorite WHERE doaId = :doaId")
    suspend fun deleteFavorite(doaId: Int)
}
