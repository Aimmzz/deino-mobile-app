package com.deino.feature.home.di

import com.deino.feature.home.presentation.HomeViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val homeModule = module {
    viewModel {
        HomeViewModel(
            settings = get(),
            quranDownload = get(),
            lastRead = get(),
            tilawah = get(),
            target = get(),
            prayers = get(),
        )
    }
}
