package com.deino.core.database.entity

import androidx.room3.Entity
import androidx.room3.Index
import androidx.room3.PrimaryKey

/** Label bookmark buatan pengguna, misalnya Hafalan atau Favorit. [colorKey] mengacu ke LabelColor. */
@Entity(tableName = "bookmark_label", indices = [Index("name", unique = true)])
data class BookmarkLabelEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val colorKey: String,
    val createdAt: Long,
)
