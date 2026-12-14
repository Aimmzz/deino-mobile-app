package com.deino.core.prayer.di

import com.deino.core.prayer.data.PrayerApi
import com.deino.core.prayer.domain.PrayerRepository
import com.deino.core.prayer.qibla.QiblaRepository
import com.deino.core.prayer.reminder.PrayerReminderSync
import org.koin.core.module.Module
import org.koin.dsl.module

val prayerModule = module {
    includes(prayerPlatformModule)
    single { PrayerApi(get()) }
    single { PrayerRepository(api = get(), dao = get(), settings = get()) }
    single { PrayerReminderSync(repository = get(), settings = get(), scheduler = get()) }
    single { QiblaRepository(settings = get(), prayers = get(), locator = get()) }
}

/** Penjadwal pengingat milik platform. */
internal expect val prayerPlatformModule: Module
