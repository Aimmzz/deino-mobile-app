package com.deino.core.prayer.domain

import com.deino.core.common.result.AppResult
import com.deino.core.database.dao.PrayerDao
import com.deino.core.database.entity.PrayerLogEntity
import com.deino.core.database.entity.PrayerScheduleEntity
import com.deino.core.datastore.AppSettingsRepository
import com.deino.core.datastore.PrayerLocation
import com.deino.core.platform.location.DeviceArea
import com.deino.core.prayer.data.PrayerApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlin.time.Clock

/**
 * Jadwal sholat dan catatan sholat harian.
 * Jadwal diambil per bulan dari myQuran lalu disimpan di Room, jadi tetap tampil saat offline.
 */
class PrayerRepository internal constructor(
    private val api: PrayerApi,
    private val dao: PrayerDao,
    private val settings: AppSettingsRepository,
    private val clock: Clock = Clock.System,
) {
    val location: Flow<PrayerLocation?> = settings.prayerLocation

    suspend fun searchLocations(query: String): AppResult<List<PrayerLocation>> {
        if (query.trim().length < MIN_QUERY) return AppResult.Success(emptyList())
        return when (val result = api.searchLocations(query.trim())) {
            is AppResult.Failure -> result
            is AppResult.Success -> AppResult.Success(result.data.map { PrayerLocation(it.id, it.lokasi.toLocationName()) })
        }
    }

    /**
     * Cocokkan wilayah dari GPS dengan kab/kota myQuran.
     * Hasil sukses berisi null bila wilayahnya tidak dikenali.
     */
    suspend fun findLocation(area: DeviceArea): AppResult<PrayerLocation?> {
        for (name in listOfNotNull(area.district, area.locality)) {
            val wanted = name.toAreaName()
            for (keyword in wanted.searchKeywords()) {
                when (val result = searchLocations(keyword)) {
                    is AppResult.Failure -> return result
                    is AppResult.Success -> wanted.bestMatch(result.data)?.let { match ->
                        return AppResult.Success(match.copy(province = area.province ?: match.province))
                    }
                }
            }
        }
        return AppResult.Success(null)
    }

    /** Sholat yang pengingatnya aktif. */
    val reminders: Flow<Set<Prayer>> = settings.prayerReminders.map { names ->
        names.mapNotNull { name -> Prayer.entries.firstOrNull { it.name == name } }.toSet()
    }

    /** Nyalakan atau matikan pengingat semua sholat sekaligus. */
    suspend fun setAllReminders(enabled: Boolean) {
        settings.setPrayerReminders(if (enabled) Prayer.entries.map { it.name }.toSet() else emptySet())
    }

    suspend fun setReminder(prayer: Prayer, enabled: Boolean) {
        val current = reminders.first()
        settings.setPrayerReminders((if (enabled) current + prayer else current - prayer).map { it.name }.toSet())
    }

    suspend fun setLocation(location: PrayerLocation) {
        settings.setPrayerLocation(location)
    }

    fun schedule(locationId: String, date: LocalDate): Flow<DaySchedule?> =
        dao.observeSchedule(locationId, date.toEpochDays()).map { it?.toDomain() }

    /** Unduh jadwal sebulan bila hari [date] belum ada di HP. */
    suspend fun ensureSchedule(locationId: String, date: LocalDate): AppResult<Unit> {
        if (dao.countSchedule(locationId, date.toEpochDays()) > 0) return AppResult.Success(Unit)
        val month = "${date.year}-${date.month.ordinal.plus(1).toString().padStart(2, '0')}"
        return when (val result = api.getMonthSchedule(locationId, month)) {
            is AppResult.Failure -> result
            is AppResult.Success -> {
                val month = result.data
                dao.upsertSchedules(
                    month.jadwal.mapNotNull { (day, s) ->
                        val epochDay = runCatching { LocalDate.parse(day).toEpochDays() }.getOrNull() ?: return@mapNotNull null
                        PrayerScheduleEntity(
                            locationId, epochDay, s.imsak, s.subuh, s.terbit, s.dhuha, s.dzuhur, s.ashar, s.maghrib, s.isya,
                        )
                    },
                )
                dao.deleteSchedulesOtherThan(locationId, beforeEpochDay = date.toEpochDays() - KEEP_PAST_DAYS)
                // Pencarian tidak menyertakan provinsi; lengkapi dari jadwal.
                val current = settings.prayerLocation.first()
                if (current?.id == locationId && current.province == null && month.prov != null) {
                    settings.setPrayerLocation(current.copy(province = month.prov.toLocationName()))
                }
                AppResult.Success(Unit)
            }
        }
    }

    fun prayedOn(date: LocalDate): Flow<Set<Prayer>> =
        dao.observeLoggedPrayers(date.toEpochDays()).map { names ->
            names.mapNotNull { name -> Prayer.entries.firstOrNull { it.name == name } }.toSet()
        }

    suspend fun setPrayed(date: LocalDate, prayer: Prayer, prayed: Boolean) {
        if (prayed) {
            dao.insertLog(PrayerLogEntity(date.toEpochDays(), prayer.name, clock.now().toEpochMilliseconds()))
        } else {
            dao.deleteLog(date.toEpochDays(), prayer.name)
        }
    }

    private companion object {
        const val MIN_QUERY = 3
        const val KEEP_PAST_DAYS = 7
    }
}

/** "KOTA KEDIRI" jadi "Kota Kediri", "KAB. KEDIRI" jadi "Kab. Kediri". */
internal fun String.toLocationName(): String =
    trim().lowercase().split(' ').filter { it.isNotEmpty() }
        .joinToString(" ") { word -> if (word in ACRONYMS) word.uppercase() else word.replaceFirstChar { it.uppercase() } }

/** "DKI Jakarta", "DI Yogyakarta". */
private val ACRONYMS = setOf("dki", "di", "diy")

private fun PrayerScheduleEntity.toDomain(): DaySchedule? = runCatching {
    DaySchedule(
        date = LocalDate.fromEpochDays(epochDay),
        imsak = LocalTime.parse(imsak),
        terbit = LocalTime.parse(terbit),
        dhuha = LocalTime.parse(dhuha),
        prayers = mapOf(
            Prayer.Subuh to LocalTime.parse(subuh),
            Prayer.Dzuhur to LocalTime.parse(dzuhur),
            Prayer.Ashar to LocalTime.parse(ashar),
            Prayer.Maghrib to LocalTime.parse(maghrib),
            Prayer.Isya to LocalTime.parse(isya),
        ),
    )
}.getOrNull()
