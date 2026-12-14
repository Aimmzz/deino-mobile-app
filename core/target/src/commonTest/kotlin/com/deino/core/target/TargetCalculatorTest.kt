package com.deino.core.target

import com.deino.core.prayer.domain.Prayer
import com.deino.core.target.domain.IbadahKind
import com.deino.core.target.domain.StreakDayStatus
import com.deino.core.target.domain.TargetKind
import com.deino.core.target.domain.buildTargetSummary
import com.deino.core.target.domain.StoredTarget
import com.deino.core.target.domain.TargetInputs
import com.deino.core.target.domain.longestRun
import com.deino.core.target.domain.nextFastingLabel
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class TargetCalculatorTest {
    // Senin, 14 Desember 2026.
    private val today = LocalDate(2026, 12, 14)
    private val day = today.toEpochDays()

    private fun inputs(
        prayers: Map<Long, Set<Prayer>> = emptyMap(),
        ibadah: Map<IbadahKind, Set<Long>> = emptyMap(),
        targets: List<StoredTarget> = emptyList(),
    ) = TargetInputs(today, prayers, ibadah, targets, khatamJuzDone = 6, distinctPagesEver = 120, tilawahPagesTotal = 10)

    @Test
    fun streakCountsFullDaysEndingYesterdayWhenTodayIsIncomplete() {
        val all = Prayer.entries.toSet()
        val summary = buildTargetSummary(
            inputs(prayers = mapOf(day - 3 to all, day - 2 to all, day - 1 to all, day to setOf(Prayer.Subuh))),
        )
        assertEquals(3, summary.streakDays)
        assertEquals(false, summary.todayComplete)
        // Senin hari ini: belum lengkap, sisanya hari mendatang.
        assertEquals(StreakDayStatus.Today, summary.week.first().status)
        assertEquals(StreakDayStatus.Future, summary.week.last().status)
        // 16 sholat x 10 + 10 halaman x 2.
        assertEquals(180, summary.xp)
    }

    @Test
    fun monthlyTargetsCountOnlyThisMonth() {
        val summary = buildTargetSummary(
            inputs(
                ibadah = mapOf(IbadahKind.Dhuha to setOf(day, day - 1, LocalDate(2026, 11, 30).toEpochDays())),
                targets = listOf(StoredTarget(1, TargetKind.Dhuha, 20, day), StoredTarget(2, TargetKind.Khatam, 30, day - 10)),
            ),
        )
        val dhuha = summary.targets.first { it.kind == TargetKind.Dhuha }
        assertEquals("2 dari 20", dhuha.progressLabel)
        assertEquals("Sisa 18 hari", dhuha.timeLabel)
        val khatam = summary.targets.first { it.kind == TargetKind.Khatam }
        assertEquals("6 dari 30 juz", khatam.progressLabel)
        assertEquals("Sisa 20 hari", khatam.timeLabel)
        assertTrue(summary.badges.first { it.id == "pages_100" }.earned)
    }

    @Test
    fun puasaSeninKamisFollowsTheCalendar() {
        val summary = buildTargetSummary(inputs(targets = listOf(StoredTarget(1, TargetKind.PuasaSeninKamis, 0, day))))
        // Desember 2026: Senin 7, 14, 21, 28 dan Kamis 3, 10, 17, 24, 31.
        assertEquals(9, summary.targets.single().goal)
        assertEquals("Hari ini", nextFastingLabel(today, emptySet()))
        assertEquals("Kamis", nextFastingLabel(today, setOf(day)))
        assertEquals("Senin depan", nextFastingLabel(LocalDate(2026, 12, 17), setOf(day + 3)))
    }

    @Test
    fun longestRunFindsTheBestStreak() {
        assertEquals(3, longestRun(setOf(1, 2, 3, 7, 8)))
        assertEquals(0, longestRun(emptySet()))
    }
}
