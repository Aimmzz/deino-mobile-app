package com.deino.feature.quran.di

import com.deino.feature.quran.bookmark.BookmarkViewModel
import com.deino.feature.quran.download.QuranDownloadViewModel
import com.deino.feature.quran.reader.ReaderViewModel
import com.deino.feature.quran.surahlist.SurahListViewModel
import com.deino.feature.quran.tilawah.TilawahViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val quranFeatureModule = module {
    viewModelOf(::QuranDownloadViewModel)
    viewModelOf(::SurahListViewModel)
    viewModelOf(::BookmarkViewModel)
    viewModelOf(::TilawahViewModel)
    viewModel { (surah: Int, ayah: Int) ->
        ReaderViewModel(
            initialSurah = surah,
            initialAyah = ayah,
            reading = get(),
            bookmarkRepository = get(),
            tafsirRepository = get(),
            lastReadRepository = get(),
            tilawahRepository = get(),
            settings = get(),
            audioPlayer = get(),
            sharer = get(),
            connectivity = get(),
        )
    }
}
