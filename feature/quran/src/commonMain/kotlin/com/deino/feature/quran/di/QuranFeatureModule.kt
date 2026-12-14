package com.deino.feature.quran.di

import com.deino.feature.quran.download.QuranDownloadViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val quranFeatureModule = module {
    viewModelOf(::QuranDownloadViewModel)
}
