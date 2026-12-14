package com.deino.core.database.entity

import androidx.room3.Entity

/** Sholat wajib yang ditandai sudah dikerjakan pada satu hari. [prayer] adalah nama enum Prayer. */
@Entity(tableName = "prayer_log", primaryKeys = ["epochDay", "prayer"])
data class PrayerLogEntity(
    val epochDay: Long,
    val prayer: String,
    val loggedAtEpochMillis: Long,
)
