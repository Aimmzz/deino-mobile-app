package com.deino.core.prayer.di

import com.deino.core.prayer.reminder.AndroidPrayerReminderScheduler
import com.deino.core.prayer.reminder.PrayerReminderScheduler
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.dsl.module

internal actual val prayerPlatformModule: Module = module {
    single<PrayerReminderScheduler> { AndroidPrayerReminderScheduler(androidContext()) }
}
