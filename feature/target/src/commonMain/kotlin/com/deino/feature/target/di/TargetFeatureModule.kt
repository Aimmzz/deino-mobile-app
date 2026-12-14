package com.deino.feature.target.di

import com.deino.feature.target.TargetViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val targetFeatureModule = module {
    viewModelOf(::TargetViewModel)
}
