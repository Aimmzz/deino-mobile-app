package com.deino.core.target.di

import com.deino.core.target.domain.TargetRepository
import com.deino.core.target.domain.UserDataRepository
import org.koin.dsl.module

val targetModule = module {
    single {
        TargetRepository(
            ibadahDao = get(),
            prayerDao = get(),
            tilawahDao = get(),
            tilawah = get(),
            prayers = get(),
        )
    }
    single { UserDataRepository(dao = get(), settings = get()) }
}
