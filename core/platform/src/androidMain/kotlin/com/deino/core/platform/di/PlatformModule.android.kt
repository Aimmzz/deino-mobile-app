package com.deino.core.platform.di

import com.deino.core.platform.connectivity.AndroidConnectivityObserver
import com.deino.core.platform.connectivity.ConnectivityObserver
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.dsl.module

actual val platformModule: Module = module {
    single<ConnectivityObserver> { AndroidConnectivityObserver(androidContext()) }
}
