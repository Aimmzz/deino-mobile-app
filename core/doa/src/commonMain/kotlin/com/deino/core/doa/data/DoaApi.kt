package com.deino.core.doa.data

import com.deino.core.common.result.AppError
import com.deino.core.common.result.AppResult
import com.deino.core.network.safeApiCall
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import kotlinx.serialization.Serializable

/** Kumpulan doa EQuran.id (https://equran.id/apidev), bersumber dari Hisnul Muslim. */
internal class DoaApi(private val client: HttpClient) {

    suspend fun getAll(): AppResult<List<DoaDto>> =
        when (val result = safeApiCall<DoaResponse> { client.get(URL) }) {
            is AppResult.Failure -> result
            is AppResult.Success -> result.data.data.takeIf { it.isNotEmpty() }?.let { AppResult.Success(it) }
                ?: AppResult.Failure(AppError.Serialization)
        }

    private companion object {
        const val URL = "https://equran.id/api/doa"
    }
}

@Serializable
internal data class DoaResponse(val data: List<DoaDto> = emptyList())

@Serializable
internal data class DoaDto(
    val id: Int,
    val grup: String,
    val nama: String,
    val ar: String,
    val tr: String,
    val idn: String,
    val tentang: String = "",
)
