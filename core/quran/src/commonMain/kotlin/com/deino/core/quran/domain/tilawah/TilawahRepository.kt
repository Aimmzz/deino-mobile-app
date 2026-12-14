package com.deino.core.quran.domain.tilawah

import com.deino.core.database.dao.DayPages
import com.deino.core.database.dao.PageJuz
import com.deino.core.database.dao.QuranDao
import com.deino.core.database.dao.TilawahDao
import com.deino.core.database.entity.TilawahLogEntity
import com.deino.core.datastore.AppSettingsRepository
import com.deino.core.quran.domain.model.QuranConstants
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.isoDayNumber
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import kotlinx.datetime.todayIn
import kotlin.math.ceil
import kotlin.time.Clock

/**
 * Catatan tilawah: halaman yang dibaca per hari, progres khatam, streak, dan target mingguan.
 * Semua dihitung dari tabel tilawah_log di HP, tanpa server.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class TilawahRepository internal constructor(
    private val dao: TilawahDao,
    private val quranDao: QuranDao,
    private val settings: AppSettingsRepository,
    private val clock: Clock = Clock.System,
) {
    private fun today(): LocalDate = clock.todayIn(TimeZone.currentSystemDefault())

    val summary: Flow<TilawahSummary> = settings.khatamStartEpochDay.flatMapLatest { start ->
        val from = start ?: 0L
        combine(
            dao.observePagesPerDay(),
            dao.observeDistinctPagesSince(from),
            dao.observeFirstDaySince(from),
            quranDao.observePageJuz(),
            settings.weeklyPageTarget,
        ) { perDay, pages, firstDay, pageJuz, target ->
            buildTilawahSummary(
                today = today(),
                perDay = perDay,
                khatamPages = pages.toSet(),
                khatamFirstDay = start ?: firstDay,
                pageJuz = pageJuz,
                weeklyTarget = target,
            )
        }
    }

    /** Dipanggil layar baca saat satu halaman cukup lama dibuka. */
    suspend fun recordPageRead(page: Int) {
        if (page !in 1..QuranConstants.TOTAL_PAGES) return
        dao.insert(
            TilawahLogEntity(
                epochDay = today().toEpochDays(),
                page = page,
                readAtEpochMillis = clock.now().toEpochMilliseconds(),
            ),
        )
    }

    /** Mulai hitungan khatam dari nol hari ini. Riwayat harian dan streak tetap ada. */
    suspend fun startNewKhatam() {
        settings.setKhatamStartEpochDay(today().toEpochDays())
    }

    suspend fun setWeeklyTarget(pages: Int) {
        settings.setWeeklyPageTarget(pages.coerceIn(MIN_WEEKLY_TARGET, MAX_WEEKLY_TARGET))
    }

    companion object {
        const val MIN_WEEKLY_TARGET = 7
        const val MAX_WEEKLY_TARGET = 140
    }
}

internal fun buildTilawahSummary(
    today: LocalDate,
    perDay: List<DayPages>,
    khatamPages: Set<Int>,
    khatamFirstDay: Long?,
    pageJuz: List<PageJuz>,
    weeklyTarget: Int,
): TilawahSummary {
    val pagesByDay = perDay.associate { it.epochDay to it.pages }
    return TilawahSummary(
        streakDays = streak(today, pagesByDay),
        khatam = KhatamProgress(
            pagesRead = khatamPages.size,
            juz = juzStatuses(khatamPages, pageJuz),
            estimatedFinish = estimateFinish(today, khatamPages.size, khatamFirstDay),
        ),
        week = week(today, pagesByDay, weeklyTarget),
    )
}

private fun streak(today: LocalDate, pagesByDay: Map<Long, Int>): Int {
    val todayDay = today.toEpochDays()
    fun read(day: Long) = (pagesByDay[day] ?: 0) > 0
    // Hari ini belum membaca tidak memutus streak; baru putus kalau kemarin juga kosong.
    var day = if (read(todayDay)) todayDay else todayDay - 1
    var count = 0
    while (read(day)) {
        count++
        day--
    }
    return count
}

private fun juzStatuses(pages: Set<Int>, pageJuz: List<PageJuz>): List<JuzStatus> {
    val pagesPerJuz = pageJuz.groupBy({ it.juz }, { it.page })
    return (1..TOTAL_JUZ).map { juz ->
        val juzPages = pagesPerJuz[juz].orEmpty()
        val read = juzPages.count { it in pages }
        when {
            read == 0 -> JuzStatus.NotStarted
            read == juzPages.size -> JuzStatus.Done
            else -> JuzStatus.InProgress
        }
    }
}

private fun estimateFinish(today: LocalDate, pagesRead: Int, firstDay: Long?): LocalDate? {
    if (firstDay == null || pagesRead == 0 || pagesRead >= QuranConstants.TOTAL_PAGES) return null
    val elapsedDays = (today.toEpochDays() - firstDay + 1).coerceAtLeast(1)
    val pagesPerDay = pagesRead.toDouble() / elapsedDays
    val daysLeft = ceil((QuranConstants.TOTAL_PAGES - pagesRead) / pagesPerDay).toInt()
    return today.plus(DatePeriod(days = daysLeft))
}

private fun week(today: LocalDate, pagesByDay: Map<Long, Int>, target: Int): WeekProgress {
    val monday = today.minus(DatePeriod(days = today.dayOfWeek.isoDayNumber - 1))
    val days = (0 until 7).map { offset ->
        val date = monday.plus(DatePeriod(days = offset))
        DayProgress(
            date = date,
            pages = pagesByDay[date.toEpochDays()] ?: 0,
            isToday = date == today,
            isFuture = date > today,
        )
    }
    return WeekProgress(days, target)
}

private const val TOTAL_JUZ = 30
