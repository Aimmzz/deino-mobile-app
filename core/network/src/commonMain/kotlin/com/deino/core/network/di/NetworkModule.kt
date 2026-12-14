package com.deino.core.network.di

import com.deino.core.network.createHttpClient
import com.deino.core.network.httpClientEngine
import kotlinx.serialization.json.Json
import org.koin.dsl.module

val networkModule = module {
    single {
        Json {
            ignoreUnknownKeys = true
            isLenient = true
            explicitNulls = false
        }
    }
    single { createHttpClient(httpClientEngine(), get()) }
}
