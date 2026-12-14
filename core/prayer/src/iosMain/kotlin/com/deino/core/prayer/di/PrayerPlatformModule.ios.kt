package com.deino.core.prayer.di

import com.deino.core.prayer.reminder.IosPrayerReminderScheduler
import com.deino.core.prayer.reminder.PrayerReminderScheduler
import org.koin.core.module.Module
import org.koin.dsl.module

internal actual val prayerPlatformModule: Module = module {
    single<PrayerReminderScheduler> { IosPrayerReminderScheduler() }
}
