package com.deino.core.prayer

import com.deino.core.datastore.AdzanMode
import com.deino.core.datastore.PrayerLocation
import com.deino.core.prayer.domain.DaySchedule
import com.deino.core.prayer.domain.Prayer
import com.deino.core.prayer.domain.bestMatch
import com.deino.core.prayer.domain.searchKeywords
import com.deino.core.prayer.domain.toAreaName
import com.deino.core.prayer.reminder.ReminderSound
import com.deino.core.prayer.reminder.toReminder
import com.deino.core.prayer.reminder.upcomingReminders
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class PrayerReminderTest {
    private val kediri = listOf(PrayerLocation("kab", "Kab. Kediri"), PrayerLocation("kota", "Kota Kediri"))

    @Test
    fun geocoderNamesMatchKabupatenOrKota() {
        assertEquals("kab", "Kabupaten Kediri".toAreaName().bestMatch(kediri)?.id)
        assertEquals("kota", "Kota Kediri".toAreaName().bestMatch(kediri)?.id)
        assertEquals("kab", "Kediri".toAreaName().bestMatch(kediri)?.id)
    }

    @Test
    fun jakartaDistrictsFallBackToKotaJakarta() {
        val area = "Kota Jakarta Selatan".toAreaName()
        assertEquals(listOf("jakarta selatan", "jakarta"), area.searchKeywords())
        assertEquals("jkt", area.bestMatch(listOf(PrayerLocation("jkt", "Kota Jakarta")))?.id)
        assertNull("Kabupaten Bogor".toAreaName().bestMatch(kediri))
    }

    @Test
    fun remindersSkipPastTimesAndDisabledPrayers() {
        val day = LocalDate(2026, 12, 14)
        fun schedule(date: LocalDate) = DaySchedule(
            date = date,
            imsak = LocalTime(3, 36),
            terbit = LocalTime(5, 6),
            dhuha = LocalTime(5, 35),
            prayers = Prayer.entries.zip(listOf(LocalTime(3, 46), LocalTime(11, 30), LocalTime(14, 56), LocalTime(17, 47), LocalTime(19, 3))).toMap(),
        )
        val reminders = upcomingReminders(
            now = LocalDateTime(day, LocalTime(15, 0)),
            schedules = listOf(schedule(LocalDate(2026, 12, 15)), schedule(day)),
            enabled = setOf(Prayer.Subuh, Prayer.Maghrib),
            locationName = "Kota Kediri",
        )
        assertEquals(
            listOf(
                Prayer.Maghrib to LocalDateTime(day, LocalTime(17, 47)),
                Prayer.Subuh to LocalDateTime(LocalDate(2026, 12, 15), LocalTime(3, 46)),
                Prayer.Maghrib to LocalDateTime(LocalDate(2026, 12, 15), LocalTime(17, 47)),
            ),
            reminders.map { it.prayer to it.at },
        )
    }
}

class AdzanSoundTest {
    private fun reminder(prayer: Prayer) = com.deino.core.prayer.reminder.PrayerReminder(
        prayer,
        LocalDateTime(LocalDate(2026, 12, 18), LocalTime(4, 0)),
        "Kota Kediri",
    )

    @Test
    fun subuhGetsItsOwnAdzanAndOthersTheRegularOne() {
        assertEquals(ReminderSound.AdzanSubuh, reminder(Prayer.Subuh).toReminder(AdzanMode.FULL).sound)
        assertEquals(ReminderSound.Adzan, reminder(Prayer.Maghrib).toReminder(AdzanMode.FULL).sound)
    }

    @Test
    fun takbirModeUsesTheShortClipForEveryPrayer() {
        assertEquals(ReminderSound.Takbir, reminder(Prayer.Subuh).toReminder(AdzanMode.TAKBIR).sound)
        assertEquals(ReminderSound.Takbir, reminder(Prayer.Isya).toReminder(AdzanMode.TAKBIR).sound)
    }

    @Test
    fun adzanOffFallsBackToTheDefaultSound() {
        assertEquals(ReminderSound.Default, reminder(Prayer.Subuh).toReminder(AdzanMode.OFF).sound)
    }
}

class TilawahReminderTest {
    @Test
    fun dailyTilawahRemindersSkipTodayWhenTheTimeHasPassed() {
        val today = kotlinx.datetime.LocalDate(2026, 12, 14)
        val days = listOf(today, kotlinx.datetime.LocalDate(2026, 12, 15))
        val reminders = com.deino.core.prayer.reminder.tilawahReminders(
            now = LocalDateTime(today, LocalTime(6, 0)),
            days = days,
            minuteOfDay = 5 * 60 + 30,
        )
        assertEquals(listOf(LocalDateTime(days[1], LocalTime(5, 30))), reminders.map { it.at })
        assertEquals(com.deino.core.prayer.reminder.TILAWAH_SLOT, reminders.single().slot)
    }
}
