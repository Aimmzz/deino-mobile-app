package com.deino.core.quran.di

import com.deino.core.quran.data.download.QuranDownloader
import com.deino.core.quran.data.remote.QuranApi
import com.deino.core.quran.domain.QuranDownloadRepository
import com.deino.core.quran.domain.reading.BookmarkRepository
import com.deino.core.quran.domain.reading.LastReadRepository
import com.deino.core.quran.domain.reading.QuranReadingRepository
import com.deino.core.quran.domain.reading.TafsirRepository
import com.deino.core.quran.domain.tilawah.TilawahRepository
import org.koin.core.module.Module
import org.koin.dsl.module

/** Menyediakan QuranDownloadScheduler per platform. */
internal expect val platformQuranModule: Module

val quranModule = module {
    includes(platformQuranModule)
    single { QuranApi(get()) }
    single { QuranDownloader(api = get(), dao = get()) }
    single { QuranDownloadRepository(dao = get(), downloader = get(), connectivity = get(), scheduler = get()) }
    single { QuranReadingRepository(dao = get()) }
    single { BookmarkRepository(dao = get()) }
    single { TafsirRepository(api = get()) }
    single { LastReadRepository(settings = get(), dao = get()) }
    single { TilawahRepository(dao = get(), quranDao = get(), settings = get()) }
}
