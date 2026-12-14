package com.deino.core.target.domain

import com.deino.core.database.dao.IbadahDao
import com.deino.core.database.dao.PrayerDao
import com.deino.core.database.dao.TilawahDao
import com.deino.core.database.entity.IbadahLogEntity
import com.deino.core.database.entity.IbadahTargetEntity
import com.deino.core.prayer.domain.Prayer
import com.deino.core.prayer.domain.PrayerRepository
import com.deino.core.quran.domain.tilawah.JuzStatus
import com.deino.core.quran.domain.tilawah.TilawahRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.delay
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn
import kotlin.time.Clock

/** Target ibadah, streak sholat, badge, dan XP. Semuanya dihitung dari catatan di Room. */
@OptIn(ExperimentalCoroutinesApi::class)
class TargetRepository internal constructor(
    private val ibadahDao: IbadahDao,
    private val prayerDao: PrayerDao,
    private val tilawahDao: TilawahDao,
    private val tilawah: TilawahRepository,
    private val prayers: PrayerRepository,
    private val clock: Clock = Clock.System,
) {
    fun today(): LocalDate = clock.todayIn(TimeZone.currentSystemDefault())

    /** Tanggal hari ini, berganti sendiri lewat tengah malam. */
    private val todayFlow: Flow<LocalDate> = flow {
        while (true) {
            emit(today())
            delay(MINUTE_MS)
        }
    }.distinctUntilChanged()

    private val ibadahByKind: Flow<Map<IbadahKind, Set<Long>>> = ibadahDao.observeLogs().combine(todayFlow) { logs, _ ->
        logs.mapNotNull { log -> IbadahKind.entries.firstOrNull { it.name == log.kind }?.let { it to log.epochDay } }
            .groupBy({ it.first }, { it.second })
            .mapValues { it.value.toSet() }
    }

    private val prayersByDay: Flow<Map<Long, Set<Prayer>>> = prayerDao.observeAllLogs().combine(todayFlow) { logs, _ ->
        logs.mapNotNull { log -> Prayer.entries.firstOrNull { it.name == log.prayer }?.let { log.epochDay to it } }
            .groupBy({ it.first }, { it.second })
            .mapValues { it.value.toSet() }
    }

    val summary: Flow<TargetSummary> = combine(
        todayFlow,
        prayersByDay,
        ibadahByKind,
        ibadahDao.observeTargets(),
        combine(tilawah.summary, tilawahDao.observeDistinctPageCount(), tilawahDao.observePagesPerDay()) { s, distinct, perDay ->
            TilawahNumbers(s.khatam.juz.count { it == JuzStatus.Done }, distinct, perDay.associate { it.epochDay to it.pages })
        },
    ) { today, prayers, ibadah, targets, tilawahNumbers ->
        buildTargetSummary(
            TargetInputs(
                today = today,
                prayers = prayers,
                ibadah = ibadah,
                targets = targets.mapNotNull { entity ->
                    TargetKind.entries.firstOrNull { it.name == entity.kind }
                        ?.let { StoredTarget(entity.id, it, entity.goal, entity.startEpochDay) }
                },
                khatamJuzDone = tilawahNumbers.juzDone,
                distinctPagesEver = tilawahNumbers.distinctPages,
                tilawahPagesTotal = tilawahNumbers.pagesByDay.values.sum(),
                tilawahPagesByDay = tilawahNumbers.pagesByDay,
            ),
        )
    }

    /** Catatan ibadah hari ini. */
    val todayLog: Flow<DayLog> = todayFlow.flatMapLatest { today ->
        val day = today.toEpochDays()
        combine(prayers.prayedOn(today), ibadahByKind, tilawahDao.observePagesPerDay()) { prayed, ibadah, perDay ->
            DayLog(
                prayers = prayed,
                ibadah = ibadah.filterValues { day in it }.keys,
                tilawahPages = perDay.firstOrNull { it.epochDay == day }?.pages ?: 0,
            )
        }
    }

    /** Simpan lembar catatan hari ini: hanya yang berubah yang ditulis. */
    suspend fun saveDay(date: LocalDate, before: DayLog, prayed: Set<Prayer>, ibadah: Set<IbadahKind>) {
        Prayer.entries.forEach { prayer ->
            val now = prayer in prayed
            if (now != (prayer in before.prayers)) prayers.setPrayed(date, prayer, now)
        }
        val day = date.toEpochDays()
        IbadahKind.entries.forEach { kind ->
            val now = kind in ibadah
            if (now == (kind in before.ibadah)) return@forEach
            if (now) {
                ibadahDao.insertLog(IbadahLogEntity(day, kind.name, clock.now().toEpochMilliseconds()))
            } else {
                ibadahDao.deleteLog(day, kind.name)
            }
        }
    }

    /** Catat satu ibadah hari ini, misalnya setelah dzikir pagi selesai. Mengembalikan true bila baru tercatat. */
    suspend fun logToday(kind: IbadahKind): Boolean {
        val day = today().toEpochDays()
        val already = ibadahDao.observeLogs().first().any { it.epochDay == day && it.kind == kind.name }
        if (!already) ibadahDao.insertLog(IbadahLogEntity(day, kind.name, clock.now().toEpochMilliseconds()))
        return !already
    }

    /** Satu target aktif untuk tiap jenis: target baru menggantikan yang lama. */
    suspend fun addTarget(kind: TargetKind, goal: Int) {
        ibadahDao.deleteTargetsOfKind(kind.name)
        ibadahDao.insertTarget(
            IbadahTargetEntity(
                kind = kind.name,
                goal = goal,
                startEpochDay = today().toEpochDays(),
                createdAtEpochMillis = clock.now().toEpochMilliseconds(),
            ),
        )
    }

    suspend fun deleteTarget(id: Long) {
        ibadahDao.deleteTarget(id)
    }

    private data class TilawahNumbers(val juzDone: Int, val distinctPages: Int, val pagesByDay: Map<Long, Int>)

    private companion object {
        const val MINUTE_MS = 60_000L
    }
}
