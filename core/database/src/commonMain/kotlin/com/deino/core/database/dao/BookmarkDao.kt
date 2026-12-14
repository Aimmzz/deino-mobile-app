package com.deino.core.database.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import com.deino.core.database.entity.BookmarkEntity
import com.deino.core.database.entity.BookmarkLabelEntity
import kotlinx.coroutines.flow.Flow

/** Bookmark beserta label, nama surah, dan terjemah ayatnya, untuk layar Bookmark. */
data class BookmarkWithDetail(
    val surahNumber: Int,
    val ayahNumber: Int,
    val createdAt: Long,
    val labelId: Long?,
    val labelName: String?,
    val labelColorKey: String?,
    val surahName: String,
    val page: Int?,
    val translation: String?,
)

@Dao
interface BookmarkDao {
    @Query(
        """
        SELECT b.surahNumber, b.ayahNumber, b.createdAt, b.labelId,
            l.name AS labelName, l.colorKey AS labelColorKey,
            s.nameLatin AS surahName, a.page, a.translation
        FROM bookmark b
        JOIN surah s ON s.number = b.surahNumber
        LEFT JOIN bookmark_label l ON l.id = b.labelId
        LEFT JOIN ayah a ON a.surahNumber = b.surahNumber AND a.ayahNumber = b.ayahNumber
        ORDER BY b.createdAt DESC
        """,
    )
    fun observeBookmarks(): Flow<List<BookmarkWithDetail>>

    @Query("SELECT * FROM bookmark WHERE surahNumber = :surahNumber")
    fun observeBookmarksInSurah(surahNumber: Int): Flow<List<BookmarkEntity>>

    @Query("SELECT * FROM bookmark WHERE surahNumber = :surahNumber AND ayahNumber = :ayahNumber")
    suspend fun getBookmark(surahNumber: Int, ayahNumber: Int): BookmarkEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBookmark(bookmark: BookmarkEntity)

    @Query("DELETE FROM bookmark WHERE surahNumber = :surahNumber AND ayahNumber = :ayahNumber")
    suspend fun deleteBookmark(surahNumber: Int, ayahNumber: Int)

    @Query("SELECT * FROM bookmark_label ORDER BY createdAt, id")
    fun observeLabels(): Flow<List<BookmarkLabelEntity>>

    @Query("SELECT COUNT(*) FROM bookmark_label")
    suspend fun countLabels(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertLabel(label: BookmarkLabelEntity): Long
}
