package com.deino.core.datastore.di

import com.deino.core.datastore.AppSettingsRepository
import org.koin.core.module.Module
import org.koin.dsl.module

/** Menyediakan DataStore<Preferences> dengan path file per platform. */
internal expect val platformDataStoreModule: Module

val dataStoreModule = module {
    includes(platformDataStoreModule)
    single { AppSettingsRepository(get()) }
}
