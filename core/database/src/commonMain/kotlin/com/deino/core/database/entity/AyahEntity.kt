package com.deino.core.database.entity

import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index

/** Teks Arab + terjemah Kemenag satu ayat. Tafsir dan audio tidak disimpan (diambil saat dibutuhkan). */
@Entity(
    tableName = "ayah",
    primaryKeys = ["surahNumber", "ayahNumber"],
    foreignKeys = [
        ForeignKey(
            entity = SurahEntity::class,
            parentColumns = ["number"],
            childColumns = ["surahNumber"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("page"), Index("juz")],
)
data class AyahEntity(
    val surahNumber: Int,
    val ayahNumber: Int,
    val textArabic: String,
    val translation: String,
    val page: Int,
    val juz: Int,
)
