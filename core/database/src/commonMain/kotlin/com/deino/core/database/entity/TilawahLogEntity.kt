package com.deino.core.database.entity

import androidx.room3.Entity
import androidx.room3.Index

/**
 * Satu halaman mushaf yang dibaca pada satu hari (hari lokal, dalam epoch day).
 * Membaca halaman yang sama dua kali di hari yang sama tetap dihitung satu.
 */
@Entity(
    tableName = "tilawah_log",
    primaryKeys = ["epochDay", "page"],
    indices = [Index("page")],
)
data class TilawahLogEntity(
    val epochDay: Long,
    val page: Int,
    val readAtEpochMillis: Long,
)
