package com.deino.core.prayer.di

import com.deino.core.prayer.data.PrayerApi
import com.deino.core.prayer.domain.PrayerRepository
import org.koin.dsl.module

val prayerModule = module {
    single { PrayerApi(get()) }
    single { PrayerRepository(api = get(), dao = get(), settings = get()) }
}
