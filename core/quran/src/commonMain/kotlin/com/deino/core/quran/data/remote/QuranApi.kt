package com.deino.core.quran.data.remote

import com.deino.core.common.result.AppError
import com.deino.core.common.result.AppResult
import com.deino.core.network.safeApiCall
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.parameter

/** Endpoint Quran myQuran v3 yang dipakai untuk unduhan awal. */
internal class QuranApi(private val client: HttpClient) {

    suspend fun getSurahs(): AppResult<List<SurahDto>> =
        safeApiCall<ApiResponse<List<SurahDto>>> { client.get("quran") }.unwrap()

    /** Satu halaman ayat sebuah surah. myQuran membatasi [limit] maksimal 100. */
    suspend fun getSurahPage(surah: Int, page: Int, limit: Int = PAGE_LIMIT): AppResult<Page> =
        when (
            val result = safeApiCall<ApiResponse<SurahDetailDto>> {
                client.get("quran/$surah") {
                    parameter("page", page)
                    parameter("limit", limit)
                }
            }
        ) {
            is AppResult.Failure -> result
            is AppResult.Success -> {
                val body = result.data
                val data = body.data
                if (!body.status || data == null) {
                    AppResult.Failure(AppError.Serialization)
                } else {
                    AppResult.Success(Page(data, body.pagination?.total ?: data.ayahs.size))
                }
            }
        }

    /** Satu ayat lengkap dengan tafsir. Dipanggil saat sheet tafsir dibuka; hasilnya tidak disimpan. */
    suspend fun getAyahTafsir(surah: Int, ayah: Int): AppResult<AyahTafsirDto> =
        safeApiCall<ApiResponse<AyahTafsirDto>> { client.get("quran/$surah/$ayah") }.unwrap()

    data class Page(val detail: SurahDetailDto, val totalAyahs: Int)

    companion object {
        const val PAGE_LIMIT = 100
    }
}

private fun <T> AppResult<ApiResponse<T>>.unwrap(): AppResult<T> = when (this) {
    is AppResult.Failure -> this
    is AppResult.Success -> data.data
        ?.takeIf { data.status }
        ?.let { AppResult.Success(it) }
        ?: AppResult.Failure(AppError.Serialization)
}
