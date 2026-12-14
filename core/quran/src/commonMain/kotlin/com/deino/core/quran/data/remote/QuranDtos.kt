package com.deino.core.quran.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Amplop respons myQuran v3: `{ status, data, pagination }`. Field lain (tafsir, audio) diabaikan. */
@Serializable
internal data class ApiResponse<T>(
    val status: Boolean,
    val data: T? = null,
    val message: String? = null,
    val pagination: PaginationDto? = null,
)

@Serializable
internal data class PaginationDto(
    val page: Int,
    val limit: Int,
    val total: Int,
)

@Serializable
internal data class SurahDto(
    val number: Int,
    @SerialName("name_latin") val nameLatin: String,
    @SerialName("name_arabic") val nameArabic: String? = null,
    @SerialName("number_of_ayahs") val numberOfAyahs: Int,
    val translation: String,
    val revelation: String,
)

@Serializable
internal data class SurahDetailDto(
    val number: Int,
    @SerialName("name_arabic") val nameArabic: String? = null,
    val ayahs: List<AyahDto> = emptyList(),
)

@Serializable
internal data class AyahDto(
    @SerialName("surah_number") val surahNumber: Int,
    @SerialName("ayah_number") val ayahNumber: Int,
    val arab: String,
    val translation: String,
    val meta: AyahMetaDto,
)

@Serializable
internal data class AyahMetaDto(
    val juz: Int,
    val page: Int,
)

@Serializable
internal data class AyahTafsirDto(
    @SerialName("surah_number") val surahNumber: Int,
    @SerialName("ayah_number") val ayahNumber: Int,
    val tafsir: TafsirDto,
)

@Serializable
internal data class TafsirDto(
    val kemenag: KemenagTafsirDto? = null,
    val quraish: String? = null,
    val jalalayn: String? = null,
)

@Serializable
internal data class KemenagTafsirDto(
    val short: String? = null,
    val long: String? = null,
)
