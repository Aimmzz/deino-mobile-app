package com.deino.feature.doa.di

import com.deino.feature.doa.detail.DoaDetailViewModel
import com.deino.feature.doa.dzikir.DzikirViewModel
import com.deino.feature.doa.list.DoaListViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val doaFeatureModule = module {
    viewModelOf(::DoaListViewModel)
    viewModel { params -> DzikirViewModel(set = params.get(), targets = get()) }
    viewModel { params -> DoaDetailViewModel(doaId = params.get(), repository = get(), sharer = get()) }
}
