package com.deino.core.doa.domain

data class Doa(
    val id: Int,
    val group: String,
    val name: String,
    val arabic: String,
    val latin: String,
    val translation: String,
    /** Dalil dan sumber, contoh "HR. Muslim ...\nSumber: Hisnul Muslim." */
    val about: String,
    val isFavorite: Boolean,
) {
    val category: DoaCategory get() = DoaCategory.of(group)
}

/** Kategori ringkas untuk chip filter; dipetakan dari nama grup EQuran.id. */
enum class DoaCategory(val label: String, private val keywords: List<String>) {
    Harian("Harian", listOf("tidur", "kamar mandi", "wudhu", "berpakaian", "makan", "rumah", "majelis")),
    Sholat("Sholat dan dzikir", listOf("shalat", "adzan", "dzikir", "istighfar", "puasa", "ramadhan", "hari raya")),
    Perjalanan("Perjalanan", listOf("perjalanan")),
    Keluarga("Keluarga", listOf("pernikahan", "istri", "anak", "orang tua")),
    Perlindungan("Perlindungan", listOf("berlindung", "perlindungan", "fenomena", "sakit", "sedih", "musuh", "zalim")),
    Lainnya("Lainnya", emptyList()),
    ;

    companion object {
        fun of(group: String): DoaCategory {
            val lower = group.lowercase()
            return entries.firstOrNull { category -> category.keywords.any { it in lower } } ?: Lainnya
        }
    }
}

sealed interface DoaSyncState {
    data object Idle : DoaSyncState
    data object Loading : DoaSyncState
    data object Failed : DoaSyncState
}

/** Satu bacaan dzikir dengan jumlah ulangannya. */
data class DzikirItem(
    val arabic: String,
    /** Null bila tidak ada transliterasi (misalnya ayat Al-Qur'an dari database). */
    val latin: String?,
    val translation: String,
    /** Ringkasan arti untuk kartu penghitung, contoh "Maha Suci Allah". */
    val shortMeaning: String,
    val count: Int,
    val source: String,
)
