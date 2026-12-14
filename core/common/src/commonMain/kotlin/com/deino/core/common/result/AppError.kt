package com.deino.core.common.result

/** Jenis kegagalan yang dipahami UI, tidak bergantung pada Ktor atau Room. */
sealed interface AppError {
    /** Tidak ada koneksi atau koneksi putus. */
    data object Offline : AppError

    /** Kuota API habis (HTTP 429). [retryAfterSeconds] diambil dari header Retry-After bila ada. */
    data class RateLimited(val retryAfterSeconds: Long?) : AppError

    /** Server membalas dengan status error selain 429. */
    data class Server(val statusCode: Int) : AppError

    /** Respons tidak bisa dibaca (format berubah, dsb). */
    data object Serialization : AppError

    data class Database(val cause: Throwable) : AppError

    data class Unknown(val cause: Throwable) : AppError
}
