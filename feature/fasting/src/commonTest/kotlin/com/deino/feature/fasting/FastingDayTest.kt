package com.deino.feature.fasting

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlin.test.Test
import kotlin.test.assertEquals

class FastingDayTest {
    private val monday = LocalDate(2026, 12, 14)
    private val maghrib = LocalTime(17, 47)

    @Test
    fun mondayCountsUntilMaghrib() {
        assertEquals(monday, nextSeninKamis(LocalDateTime(monday, LocalTime(10, 0)), maghrib))
        assertEquals(LocalDate(2026, 12, 17), nextSeninKamis(LocalDateTime(monday, LocalTime(18, 0)), maghrib))
    }

    @Test
    fun tuesdayPointsToThursday() {
        val tuesday = LocalDate(2026, 12, 15)
        assertEquals(LocalDate(2026, 12, 17), nextSeninKamis(LocalDateTime(tuesday, LocalTime(8, 0)), maghrib))
    }

    @Test
    fun labels() {
        assertEquals("Hari ini, 14 Desember", dayLabel(monday, monday))
        assertEquals("Besok, 17 Desember", dayLabel(LocalDate(2026, 12, 17), LocalDate(2026, 12, 16)))
        assertEquals("Senin, 21 Desember", dayLabel(LocalDate(2026, 12, 21), LocalDate(2026, 12, 18)))
    }

    @Test
    fun pickIndexWraps() {
        assertEquals(pickIndex(monday, 7, 0), pickIndex(monday, 7, 7))
        assertEquals((pickIndex(monday, 7, 0) + 1) % 7, pickIndex(monday, 7, 1))
    }
}
