package com.deino.core.quran.domain.reading

import com.deino.core.database.dao.BookmarkDao
import com.deino.core.database.entity.BookmarkEntity
import com.deino.core.database.entity.BookmarkLabelEntity
import com.deino.core.quran.domain.model.Bookmark
import com.deino.core.quran.domain.model.BookmarkDetail
import com.deino.core.quran.domain.model.BookmarkLabel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.time.Clock

/** Bookmark manual dan labelnya, disimpan lokal di Room. */
class BookmarkRepository internal constructor(
    private val dao: BookmarkDao,
    private val clock: Clock = Clock.System,
) {
    private val seedLock = Mutex()

    val labels: Flow<List<BookmarkLabel>> = dao.observeLabels()
        .onStart { seedDefaultLabels() }
        .map { list -> list.map { it.toDomain() } }

    val bookmarks: Flow<List<BookmarkDetail>> = dao.observeBookmarks().map { list ->
        list.map { row ->
            BookmarkDetail(
                surahNumber = row.surahNumber,
                ayahNumber = row.ayahNumber,
                surahName = row.surahName,
                page = row.page,
                translation = row.translation.orEmpty(),
                label = row.labelId?.let { id ->
                    BookmarkLabel(id = id, name = row.labelName.orEmpty(), colorKey = row.labelColorKey.orEmpty())
                },
                createdAtEpochMillis = row.createdAt,
            )
        }
    }

    fun bookmarksInSurah(surahNumber: Int): Flow<Map<Int, Bookmark>> =
        dao.observeBookmarksInSurah(surahNumber).map { list ->
            list.associate { it.ayahNumber to it.toDomain() }
        }

    /** Pasang bookmark tanpa label, atau lepas bila sudah ada. */
    suspend fun toggle(surahNumber: Int, ayahNumber: Int) {
        if (dao.getBookmark(surahNumber, ayahNumber) != null) {
            dao.deleteBookmark(surahNumber, ayahNumber)
        } else {
            dao.upsertBookmark(BookmarkEntity(surahNumber, ayahNumber, labelId = null, createdAt = now()))
        }
    }

    suspend fun remove(surahNumber: Int, ayahNumber: Int) = dao.deleteBookmark(surahNumber, ayahNumber)

    /** Simpan ayat ke [labelId]; `null` melepas label tapi bookmark tetap ada. */
    suspend fun setLabel(surahNumber: Int, ayahNumber: Int, labelId: Long?) {
        val existing = dao.getBookmark(surahNumber, ayahNumber)
        dao.upsertBookmark(
            BookmarkEntity(
                surahNumber = surahNumber,
                ayahNumber = ayahNumber,
                labelId = labelId,
                createdAt = existing?.createdAt ?: now(),
            ),
        )
    }

    /** Membuat label baru. Mengembalikan id-nya, atau `null` jika nama sudah dipakai. */
    suspend fun createLabel(name: String, colorKey: String): Long? {
        val id = dao.insertLabel(BookmarkLabelEntity(name = name.trim(), colorKey = colorKey, createdAt = now()))
        return id.takeIf { it > 0 }
    }

    private suspend fun seedDefaultLabels() = seedLock.withLock {
        if (dao.countLabels() > 0) return@withLock
        val start = now()
        DEFAULT_LABELS.forEachIndexed { index, (name, color) ->
            dao.insertLabel(BookmarkLabelEntity(name = name, colorKey = color, createdAt = start + index))
        }
    }

    private fun now(): Long = clock.now().toEpochMilliseconds()

    private companion object {
        /** Kunci warna sama dengan LabelColor di core:designsystem. */
        val DEFAULT_LABELS = listOf("Hafalan" to "green", "Favorit" to "gold", "Renungan" to "blue")
    }
}

private fun BookmarkLabelEntity.toDomain() = BookmarkLabel(id = id, name = name, colorKey = colorKey)

private fun BookmarkEntity.toDomain() = Bookmark(
    surahNumber = surahNumber,
    ayahNumber = ayahNumber,
    labelId = labelId,
    createdAtEpochMillis = createdAt,
)
