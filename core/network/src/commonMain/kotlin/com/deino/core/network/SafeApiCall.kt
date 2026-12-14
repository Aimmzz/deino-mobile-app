package com.deino.core.network

import com.deino.core.common.result.AppError
import com.deino.core.common.result.AppResult
import io.ktor.client.call.body
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.statement.HttpResponse
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.isSuccess
import kotlinx.coroutines.CancellationException
import kotlinx.io.IOException
import kotlinx.serialization.SerializationException

/**
 * Menjalankan request dan memetakan hasilnya ke [AppResult]:
 * 429 -> [AppError.RateLimited] (dengan Retry-After), putus koneksi -> [AppError.Offline].
 */
suspend inline fun <reified T> safeApiCall(request: () -> HttpResponse): AppResult<T> {
    val response = try {
        request()
    } catch (e: CancellationException) {
        throw e
    } catch (_: HttpRequestTimeoutException) {
        return AppResult.Failure(AppError.Offline)
    } catch (_: IOException) {
        return AppResult.Failure(AppError.Offline)
    } catch (e: Exception) {
        return AppResult.Failure(AppError.Unknown(e))
    }

    return when {
        response.status == HttpStatusCode.TooManyRequests -> AppResult.Failure(
            AppError.RateLimited(response.headers[HttpHeaders.RetryAfter]?.toLongOrNull()),
        )
        !response.status.isSuccess() -> AppResult.Failure(AppError.Server(response.status.value))
        else -> try {
            AppResult.Success(response.body<T>())
        } catch (_: SerializationException) {
            AppResult.Failure(AppError.Serialization)
        }
    }
}
