package com.deino.core.database.entity

import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index

/** Bookmark manual pada satu ayat. Satu ayat paling banyak satu bookmark, dengan label opsional. */
@Entity(
    tableName = "bookmark",
    primaryKeys = ["surahNumber", "ayahNumber"],
    foreignKeys = [
        ForeignKey(
            entity = BookmarkLabelEntity::class,
            parentColumns = ["id"],
            childColumns = ["labelId"],
            onDelete = ForeignKey.SET_NULL,
        ),
    ],
    indices = [Index("labelId")],
)
data class BookmarkEntity(
    val surahNumber: Int,
    val ayahNumber: Int,
    val labelId: Long?,
    val createdAt: Long,
)
