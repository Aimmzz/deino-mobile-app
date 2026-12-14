package com.deino.core.prayer.data

import com.deino.core.common.result.AppError
import com.deino.core.common.result.AppResult
import com.deino.core.network.safeApiCall
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.http.encodeURLPathPart
import kotlinx.serialization.Serializable

/** Endpoint jadwal sholat myQuran v3 (data Kemenag). */
internal class PrayerApi(private val client: HttpClient) {

    suspend fun searchLocations(query: String): AppResult<List<LocationDto>> =
        safeApiCall<PrayerResponse<List<LocationDto>>> {
            client.get("sholat/kabkota/cari/${query.encodeURLPathPart()}")
        }.orEmptyList()

    /** Jadwal satu bulan; [month] berformat "2026-12". */
    suspend fun getMonthSchedule(locationId: String, month: String): AppResult<MonthScheduleDto> =
        safeApiCall<PrayerResponse<MonthScheduleDto>> { client.get("sholat/jadwal/$locationId/$month") }.unwrap()
}

@Serializable
internal data class PrayerResponse<T>(val status: Boolean, val data: T? = null, val message: String? = null)

@Serializable
internal data class LocationDto(val id: String, val lokasi: String)

@Serializable
internal data class MonthScheduleDto(
    val id: String,
    val kabko: String,
    val prov: String? = null,
    /** Kunci "2026-12-14". */
    val jadwal: Map<String, DayScheduleDto>,
)

@Serializable
internal data class DayScheduleDto(
    val imsak: String,
    val subuh: String,
    val terbit: String,
    val dhuha: String,
    val dzuhur: String,
    val ashar: String,
    val maghrib: String,
    val isya: String,
)

// Pencarian tanpa hasil dijawab HTTP 404 dengan status false; itu bukan galat, cukup daftar kosong.
private fun AppResult<PrayerResponse<List<LocationDto>>>.orEmptyList(): AppResult<List<LocationDto>> = when (this) {
    is AppResult.Failure -> if (error == AppError.Server(NOT_FOUND)) AppResult.Success(emptyList()) else this
    is AppResult.Success -> AppResult.Success(data.data.orEmpty())
}

private fun AppResult<PrayerResponse<MonthScheduleDto>>.unwrap(): AppResult<MonthScheduleDto> = when (this) {
    is AppResult.Failure -> this
    is AppResult.Success -> data.data?.takeIf { data.status }?.let { AppResult.Success(it) }
        ?: AppResult.Failure(AppError.Serialization)
}

private const val NOT_FOUND = 404
