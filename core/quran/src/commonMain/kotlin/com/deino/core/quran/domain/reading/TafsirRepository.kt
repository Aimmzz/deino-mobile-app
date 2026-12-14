package com.deino.core.quran.domain.reading

import com.deino.core.common.result.AppResult
import com.deino.core.common.result.map
import com.deino.core.quran.data.remote.QuranApi
import com.deino.core.quran.domain.model.Tafsir

/** Tafsir diambil dari myQuran saat dibutuhkan dan tidak disimpan ke perangkat. */
class TafsirRepository internal constructor(private val api: QuranApi) {
    suspend fun tafsir(surahNumber: Int, ayahNumber: Int): AppResult<Tafsir> =
        api.getAyahTafsir(surahNumber, ayahNumber).map { dto ->
            Tafsir(
                kemenag = dto.tafsir.kemenag?.long?.takeIf { it.isNotBlank() } ?: dto.tafsir.kemenag?.short.orEmpty(),
                quraishShihab = dto.tafsir.quraish.orEmpty(),
                jalalayn = dto.tafsir.jalalayn.orEmpty(),
            )
        }
}
