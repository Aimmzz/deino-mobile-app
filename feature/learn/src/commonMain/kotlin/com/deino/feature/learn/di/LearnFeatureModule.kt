package com.deino.feature.learn.di

import com.deino.feature.learn.LearnViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val learnFeatureModule = module {
    viewModelOf(::LearnViewModel)
}
