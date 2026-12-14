package com.deino.feature.qibla.di

import com.deino.feature.qibla.QiblaViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val qiblaFeatureModule = module {
    viewModelOf(::QiblaViewModel)
}
