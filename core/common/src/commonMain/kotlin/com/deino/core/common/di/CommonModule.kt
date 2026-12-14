package com.deino.core.common.di

import com.deino.core.common.coroutines.DefaultDispatcherProvider
import com.deino.core.common.coroutines.DispatcherProvider
import org.koin.dsl.module

val commonModule = module {
    single<DispatcherProvider> { DefaultDispatcherProvider }
}
