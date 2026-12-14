package com.deino.feature.fasting.di

import com.deino.feature.fasting.FastingViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val fastingFeatureModule = module {
    viewModel { FastingViewModel(prayers = get(), targets = get()) }
}
