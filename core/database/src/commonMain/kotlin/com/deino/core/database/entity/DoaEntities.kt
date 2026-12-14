package com.deino.core.database.entity

import androidx.room3.Entity
import androidx.room3.PrimaryKey

/** Doa dari EQuran.id (bersumber dari Hisnul Muslim), disimpan agar bisa dibaca offline. */
@Entity(tableName = "doa")
data class DoaEntity(
    @PrimaryKey val id: Int,
    val group: String,
    val name: String,
    val arabic: String,
    val latin: String,
    val translation: String,
    /** Dalil dan sumber. */
    val about: String,
)

/** Doa yang ditandai favorit oleh pengguna. */
@Entity(tableName = "doa_favorite")
data class DoaFavoriteEntity(
    @PrimaryKey val doaId: Int,
    val createdAtEpochMillis: Long,
)
