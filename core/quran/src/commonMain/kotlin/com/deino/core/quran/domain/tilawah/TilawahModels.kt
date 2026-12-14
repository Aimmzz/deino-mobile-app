package com.deino.core.quran.domain.tilawah

import com.deino.core.quran.domain.model.QuranConstants
import kotlinx.datetime.LocalDate

enum class JuzStatus { NotStarted, InProgress, Done }

data class KhatamProgress(
    val pagesRead: Int,
    /** Status tiap juz, selalu 30 item. */
    val juz: List<JuzStatus>,
    /** Perkiraan tanggal khatam dari kecepatan baca sejauh ini; null bila belum bisa dihitung. */
    val estimatedFinish: LocalDate?,
) {
    val totalPages: Int get() = QuranConstants.TOTAL_PAGES
    val isComplete: Boolean get() = pagesRead >= totalPages
    val percent: Int get() = (pagesRead * 100 / totalPages).coerceIn(0, 100)
}

data class DayProgress(
    val date: LocalDate,
    val pages: Int,
    val isToday: Boolean,
    val isFuture: Boolean,
)

/** Senin sampai Minggu minggu ini. */
data class WeekProgress(val days: List<DayProgress>, val target: Int) {
    val pagesRead: Int get() = days.sumOf { it.pages }
}

data class TilawahSummary(
    /** Hari berturut-turut membaca, sampai hari ini atau kemarin. */
    val streakDays: Int,
    val khatam: KhatamProgress,
    val week: WeekProgress,
)
