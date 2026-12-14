package com.deino.core.database.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Transaction
import com.deino.core.database.entity.AyahEntity
import com.deino.core.database.entity.SurahEntity
import kotlinx.coroutines.flow.Flow

/** Ringkasan progres unduhan, dihitung langsung dari isi database. */
data class QuranStorageSummary(
    val surahCount: Int,
    val downloadedSurahCount: Int,
    val savedAyahCount: Int,
    val storedTextBytes: Long,
)

@Dao
interface QuranDao {
    @Query("SELECT * FROM surah ORDER BY number")
    fun observeSurahs(): Flow<List<SurahEntity>>

    @Query("SELECT * FROM ayah WHERE surahNumber = :surahNumber ORDER BY ayahNumber")
    fun observeAyahs(surahNumber: Int): Flow<List<AyahEntity>>

    @Query("SELECT * FROM surah WHERE number = :number")
    fun observeSurah(number: Int): Flow<SurahEntity?>

    @Query("SELECT * FROM ayah WHERE page = :page ORDER BY surahNumber, ayahNumber")
    fun observePageAyahs(page: Int): Flow<List<AyahEntity>>

    @Query("SELECT * FROM ayah WHERE surahNumber = :surahNumber AND ayahNumber = :ayahNumber")
    suspend fun getAyah(surahNumber: Int, ayahNumber: Int): AyahEntity?

    /** Ayat pertama di sebuah halaman mushaf, dipakai saat berpindah dari mode halaman ke mode per ayat. */
    @Query("SELECT * FROM ayah WHERE page = :page ORDER BY surahNumber, ayahNumber LIMIT 1")
    suspend fun getFirstAyahOfPage(page: Int): AyahEntity?

    /** Juz tiap halaman mushaf (halaman yang belum diunduh tidak ada). */
    @Query("SELECT page, MIN(juz) AS juz FROM ayah GROUP BY page")
    fun observePageJuz(): Flow<List<PageJuz>>

    @Query(
        """
        SELECT
            (SELECT COUNT(*) FROM surah) AS surahCount,
            (SELECT COUNT(*) FROM surah WHERE isDownloaded = 1) AS downloadedSurahCount,
            (SELECT COUNT(*) FROM ayah) AS savedAyahCount,
            (SELECT COALESCE(SUM(LENGTH(CAST(textArabic AS BLOB)) + LENGTH(CAST(translation AS BLOB))), 0) FROM ayah) AS storedTextBytes
        """,
    )
    fun observeStorageSummary(): Flow<QuranStorageSummary>

    @Query("SELECT COUNT(*) FROM surah")
    suspend fun countSurahs(): Int

    @Query("SELECT * FROM surah WHERE isDownloaded = 0 ORDER BY number")
    suspend fun getPendingSurahs(): List<SurahEntity>

    /** Daftar surah hanya diisi sekali; IGNORE supaya baris yang sudah ada (dan ayatnya) tidak tersentuh. */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertSurahsIfAbsent(surahs: List<SurahEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAyahs(ayahs: List<AyahEntity>)

    @Query("UPDATE surah SET isDownloaded = 1, nameArabic = :nameArabic WHERE number = :surahNumber")
    suspend fun markDownloaded(surahNumber: Int, nameArabic: String)

    /** Satu surah = satu transaksi, jadi unduhan aman dilanjutkan bila terputus. */
    @Transaction
    suspend fun saveSurah(surahNumber: Int, nameArabic: String, ayahs: List<AyahEntity>) {
        upsertAyahs(ayahs)
        markDownloaded(surahNumber, nameArabic)
    }
}

data class PageJuz(val page: Int, val juz: Int)
