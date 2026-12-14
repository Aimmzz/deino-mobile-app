package com.deino.core.quran.domain.reading

import com.deino.core.database.dao.QuranDao
import com.deino.core.database.entity.AyahEntity
import com.deino.core.database.entity.SurahEntity
import com.deino.core.quran.domain.model.Ayah
import com.deino.core.quran.domain.model.Surah
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Teks Al-Qur'an yang sudah diunduh ke Room. Layar baca hanya membaca dari sini (offline-first). */
class QuranReadingRepository internal constructor(private val dao: QuranDao) {

    val surahs: Flow<List<Surah>> = dao.observeSurahs().map { list -> list.map { it.toDomain() } }

    fun surah(number: Int): Flow<Surah?> = dao.observeSurah(number).map { it?.toDomain() }

    fun ayahs(surahNumber: Int): Flow<List<Ayah>> =
        dao.observeAyahs(surahNumber).map { list -> list.map { it.toDomain() } }

    fun pageAyahs(page: Int): Flow<List<Ayah>> = dao.observePageAyahs(page).map { list -> list.map { it.toDomain() } }

    suspend fun ayah(surahNumber: Int, ayahNumber: Int): Ayah? = dao.getAyah(surahNumber, ayahNumber)?.toDomain()

    suspend fun firstAyahOfPage(page: Int): Ayah? = dao.getFirstAyahOfPage(page)?.toDomain()
}

internal fun SurahEntity.toDomain() = Surah(
    number = number,
    nameLatin = nameLatin,
    nameArabic = nameArabic,
    translation = translation,
    revelation = revelation,
    ayahCount = ayahCount,
    isDownloaded = isDownloaded,
)

internal fun AyahEntity.toDomain() = Ayah(
    surahNumber = surahNumber,
    ayahNumber = ayahNumber,
    textArabic = textArabic.attachStrayMarks(),
    translation = translation,
    page = page,
    juz = juz,
)

/**
 * The API sometimes puts a space before a Quranic annotation mark (waqf signs such as U+08D6).
 * A mark with nothing to sit on renders as a missing glyph, so it is joined back to the word.
 * U+08D6 is also swapped for U+06D6, the same waqf sign, because the Amiri font only has the latter.
 */
internal fun String.attachStrayMarks(): String =
    replace('\u08D6', '\u06D6')
        .replace(Regex("\\s+([\\u06D6-\\u06DC\\u06DF-\\u06E8\\u06EA-\\u06ED\\u08D3-\\u08FF])"), "$1")
        .trimEnd()
