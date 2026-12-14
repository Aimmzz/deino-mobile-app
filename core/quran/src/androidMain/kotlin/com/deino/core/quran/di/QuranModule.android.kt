package com.deino.core.quran.di

import com.deino.core.quran.data.download.QuranDownloadScheduler
import com.deino.core.quran.download.WorkManagerQuranDownloadScheduler
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.dsl.module

internal actual val platformQuranModule: Module = module {
    single<QuranDownloadScheduler> { WorkManagerQuranDownloadScheduler(androidContext()) }
}
