package com.deino.core.prayer

import com.deino.core.prayer.domain.DaySchedule
import com.deino.core.prayer.domain.Prayer
import com.deino.core.prayer.domain.hasStarted
import com.deino.core.prayer.domain.toLocationName
import com.deino.core.prayer.domain.upcoming
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class PrayerScheduleTest {
    private val date = LocalDate(2026, 12, 14)

    private fun schedule(day: LocalDate = date, subuh: String = "03:46") = DaySchedule(
        date = day,
        imsak = LocalTime.parse("03:36"),
        terbit = LocalTime.parse("05:06"),
        dhuha = LocalTime.parse("05:35"),
        prayers = mapOf(
            Prayer.Subuh to LocalTime.parse(subuh),
            Prayer.Dzuhur to LocalTime.parse("11:30"),
            Prayer.Ashar to LocalTime.parse("14:56"),
            Prayer.Maghrib to LocalTime.parse("17:47"),
            Prayer.Isya to LocalTime.parse("19:03"),
        ),
    )

    private fun at(time: String) = LocalDateTime(date, LocalTime.parse(time))

    @Test
    fun nextPrayerIsTheFirstOneStillAhead() {
        val next = schedule().upcoming(at("12:50"))
        assertEquals(Prayer.Ashar, next.prayer)
        assertFalse(next.isTomorrow)
    }

    @Test
    fun afterIsyaTheNextPrayerIsTomorrowsSubuh() {
        val tomorrow = schedule(LocalDate(2026, 12, 15), subuh = "03:47")
        val next = schedule().upcoming(at("20:00"), tomorrow)
        assertEquals(Prayer.Subuh, next.prayer)
        assertTrue(next.isTomorrow)
        assertEquals(LocalDateTime(LocalDate(2026, 12, 15), LocalTime.parse("03:47")), next.at)
    }

    @Test
    fun onlyPrayersWhoseTimeHasComeCanBeMarked() {
        assertTrue(schedule().hasStarted(Prayer.Dzuhur, at("11:30")))
        assertFalse(schedule().hasStarted(Prayer.Ashar, at("14:55")))
    }

    @Test
    fun locationNamesAreTitleCased() {
        assertEquals("Kota Kediri", "KOTA KEDIRI".toLocationName())
        assertEquals("Kab. Kediri", "KAB. KEDIRI".toLocationName())
        assertEquals("DKI Jakarta", "DKI JAKARTA".toLocationName())
    }
}
