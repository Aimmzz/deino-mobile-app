package com.deino.feature.prayer.di

import com.deino.feature.prayer.location.LocationViewModel
import com.deino.feature.prayer.schedule.PrayerViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val prayerFeatureModule = module {
    viewModel { PrayerViewModel(repository = get(), scheduler = get()) }
    viewModelOf(::LocationViewModel)
}
