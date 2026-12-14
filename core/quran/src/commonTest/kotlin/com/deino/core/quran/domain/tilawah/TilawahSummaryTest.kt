package com.deino.core.quran.domain.tilawah

import com.deino.core.database.dao.DayPages
import com.deino.core.database.dao.PageJuz
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class TilawahSummaryTest {
    // Kamis.
    private val today = LocalDate(2026, 12, 17)
    private val day = today.toEpochDays()

    private fun summary(
        perDay: List<DayPages> = emptyList(),
        pages: Set<Int> = emptySet(),
        firstDay: Long? = null,
        pageJuz: List<PageJuz> = emptyList(),
    ) = buildTilawahSummary(today, perDay, pages, firstDay, pageJuz, weeklyTarget = 21)

    @Test
    fun streakCountsBackFromYesterdayWhenTodayIsEmpty() {
        val perDay = listOf(DayPages(day - 3, 2), DayPages(day - 2, 1), DayPages(day - 1, 4))
        assertEquals(3, summary(perDay).streakDays)
    }

    @Test
    fun streakBreaksOnAMissedDay() {
        val perDay = listOf(DayPages(day - 3, 2), DayPages(day, 1))
        assertEquals(1, summary(perDay).streakDays)
    }

    @Test
    fun weekRunsMondayToSundayAndMarksToday() {
        val perDay = listOf(DayPages(day - 4, 9), DayPages(day - 3, 2), DayPages(day, 5))
        val week = summary(perDay).week
        assertEquals(LocalDate(2026, 12, 14), week.days.first().date)
        assertEquals(listOf(2, 0, 0, 5, 0, 0, 0), week.days.map { it.pages })
        assertEquals(7, week.pagesRead)
        assertTrue(week.days[3].isToday)
        assertTrue(week.days[4].isFuture)
    }

    @Test
    fun juzStatusFollowsPagesRead() {
        val pageJuz = listOf(PageJuz(1, 1), PageJuz(2, 1), PageJuz(22, 2), PageJuz(23, 2))
        val juz = summary(pages = setOf(1, 2, 22), pageJuz = pageJuz).khatam.juz
        assertEquals(30, juz.size)
        assertEquals(JuzStatus.Done, juz[0])
        assertEquals(JuzStatus.InProgress, juz[1])
        assertEquals(JuzStatus.NotStarted, juz[2])
    }

    @Test
    fun finishDateFollowsReadingSpeed() {
        // 4 halaman dalam 2 hari = 2 halaman sehari; sisa 600 halaman = 300 hari lagi.
        val khatam = summary(pages = setOf(1, 2, 3, 4), firstDay = day - 1).khatam
        assertEquals(LocalDate.fromEpochDays(day + 300), khatam.estimatedFinish)
        assertNull(summary().khatam.estimatedFinish)
    }
}
