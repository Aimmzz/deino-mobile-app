package com.deino.core.database.entity

import androidx.room3.Entity
import androidx.room3.PrimaryKey

/**
 * Satu surah. [isDownloaded] menandai surah yang ayatnya sudah tersimpan lengkap,
 * supaya unduhan bisa dilanjutkan dari surah terakhir.
 * [nameArabic] baru terisi saat surah diunduh (daftar surah myQuran tidak memuatnya).
 */
@Entity(tableName = "surah")
data class SurahEntity(
    @PrimaryKey val number: Int,
    val nameLatin: String,
    val nameArabic: String = "",
    val translation: String,
    val revelation: String,
    val ayahCount: Int,
    val isDownloaded: Boolean = false,
)
