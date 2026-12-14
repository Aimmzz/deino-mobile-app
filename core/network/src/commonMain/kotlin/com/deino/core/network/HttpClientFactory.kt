package com.deino.core.network

import co.touchlab.kermit.Logger as KermitLogger
import io.ktor.client.HttpClient
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

/** Engine per platform: OkHttp di Android, Darwin di iOS. */
expect fun httpClientEngine(): HttpClientEngine

fun createHttpClient(engine: HttpClientEngine, json: Json): HttpClient = HttpClient(engine) {
    // Status non-2xx ditangani sendiri oleh safeApiCall, bukan dilempar sebagai exception.
    expectSuccess = false

    install(ContentNegotiation) { json(json) }
    install(HttpTimeout) {
        requestTimeoutMillis = MyQuranConfig.TIMEOUT_MILLIS
        connectTimeoutMillis = MyQuranConfig.TIMEOUT_MILLIS
    }
    install(Logging) {
        level = LogLevel.INFO
        logger = object : Logger {
            override fun log(message: String) = KermitLogger.withTag("Http").d { message }
        }
    }
    defaultRequest {
        url(MyQuranConfig.BASE_URL)
        contentType(ContentType.Application.Json)
    }
}
