package com.deino.core.quran.domain.model

data class Surah(
    val number: Int,
    val nameLatin: String,
    val nameArabic: String,
    val translation: String,
    val revelation: String,
    val ayahCount: Int,
    val isDownloaded: Boolean,
) {
    /** Basmalah ditampilkan sebagai kepala surah, kecuali Al-Fatihah (sudah ayat 1) dan At-Taubah. */
    val showsBasmalahHeader: Boolean get() = number != 1 && number != 9
}

data class Ayah(
    val surahNumber: Int,
    val ayahNumber: Int,
    val textArabic: String,
    val translation: String,
    val page: Int,
    val juz: Int,
) {
    /** Audio per ayat di CDN myQuran, diputar langsung (streaming) tanpa disimpan. */
    val audioUrl: String
        get() = "https://cdn.myquran.com/audio/ayah/${surahNumber.pad3()}${ayahNumber.pad3()}.mp3"
}

data class BookmarkLabel(
    val id: Long,
    val name: String,
    val colorKey: String,
)

data class Bookmark(
    val surahNumber: Int,
    val ayahNumber: Int,
    val labelId: Long?,
    val createdAtEpochMillis: Long,
)

data class BookmarkDetail(
    val surahNumber: Int,
    val ayahNumber: Int,
    val surahName: String,
    val page: Int?,
    val translation: String,
    val label: BookmarkLabel?,
    val createdAtEpochMillis: Long,
)

/** Tafsir satu ayat dari tiga sumber yang disediakan myQuran. */
data class Tafsir(
    val kemenag: String,
    val quraishShihab: String,
    val jalalayn: String,
)

data class LastRead(
    val surahNumber: Int,
    val ayahNumber: Int,
    val surahName: String,
    /** Kosong bila surah belum diunduh. */
    val surahNameArabic: String = "",
    val page: Int?,
    val juz: Int?,
    val savedAtEpochMillis: Long,
)

object QuranConstants {
    const val TOTAL_PAGES = 604
    const val BASMALAH = "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيْمِ"
}

private fun Int.pad3(): String = toString().padStart(3, '0')
