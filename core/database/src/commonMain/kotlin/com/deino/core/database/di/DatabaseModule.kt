package com.deino.core.database.di

import com.deino.core.database.DeinoDatabase
import org.koin.core.module.Module
import org.koin.dsl.module

/** Menyediakan [DeinoDatabase] per platform (butuh Context di Android, path dokumen di iOS). */
internal expect val platformDatabaseModule: Module

val databaseModule = module {
    includes(platformDatabaseModule)
    single { get<DeinoDatabase>().quranDao() }
    single { get<DeinoDatabase>().bookmarkDao() }
    single { get<DeinoDatabase>().tilawahDao() }
    single { get<DeinoDatabase>().prayerDao() }
    single { get<DeinoDatabase>().ibadahDao() }
    single { get<DeinoDatabase>().userDataDao() }
    single { get<DeinoDatabase>().doaDao() }
}
