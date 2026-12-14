package com.deino.core.database.entity

import androidx.room3.Entity

/** Jadwal sholat satu hari untuk satu kab/kota. Waktu disimpan "HH:mm" apa adanya dari myQuran. */
@Entity(tableName = "prayer_schedule", primaryKeys = ["locationId", "epochDay"])
data class PrayerScheduleEntity(
    val locationId: String,
    val epochDay: Long,
    val imsak: String,
    val subuh: String,
    val terbit: String,
    val dhuha: String,
    val dzuhur: String,
    val ashar: String,
    val maghrib: String,
    val isya: String,
)
