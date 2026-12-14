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
    val title: String,
    val arabic: String,
    val latin: String,
    val translation: String,
    /** Keterangan dari sumber, contoh "Dibaca 3x" atau "Dibaca 1x setelah salam dari shalat Shubuh". */
    val note: String,
    /** Keutamaan (fawaid); bisa kosong. */
    val virtue: String,
    val source: String,
    val count: Int,
) {
    /** True bila [note] memuat keterangan selain jumlah ulangan. */
    val hasExtraNote: Boolean get() = !note.trim().matches(Regex("Dibaca \\d+x"))
}

enum class DzikirSet(val title: String, val shortTitle: String) {
    Morning("Dzikir pagi", "Pagi"),
    Evening("Dzikir petang", "Petang"),
    AfterPrayer("Dzikir setelah sholat", "Setelah sholat"),
    ;

    val items: List<DzikirItem>
        get() = when (this) {
            Morning -> DzikirData.morning
            Evening -> DzikirData.evening
            AfterPrayer -> DzikirData.afterPrayer
        }

    companion object {
        /** Dzikir pagi selepas Subuh sampai sebelum Dzuhur, petang selepas Ashar sampai Maghrib. */
        fun suggestedAt(hour: Int): DzikirSet = when (hour) {
            in 3..10 -> Morning
            in 15..18 -> Evening
            else -> AfterPrayer
        }
    }
}
