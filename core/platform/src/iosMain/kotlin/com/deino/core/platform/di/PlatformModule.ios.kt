package com.deino.core.platform.di

import com.deino.core.platform.connectivity.ConnectivityObserver
import com.deino.core.platform.connectivity.IosConnectivityObserver
import org.koin.core.module.Module
import org.koin.dsl.module

actual val platformModule: Module = module {
    single<ConnectivityObserver> { IosConnectivityObserver() }
}
