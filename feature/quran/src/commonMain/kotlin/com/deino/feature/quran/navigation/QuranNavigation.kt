package com.deino.feature.quran.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.deino.feature.quran.bookmark.BookmarkRoute
import com.deino.feature.quran.download.QuranDownloadRoute
import com.deino.feature.quran.reader.ReaderRoute
import com.deino.feature.quran.surahlist.SurahListRoute
import com.deino.feature.quran.tilawah.TilawahRoute
import kotlinx.serialization.Serializable

@Serializable
data object QuranDownloadDestination

@Serializable
data object SurahListDestination

/** [ayah] 0 berarti mulai dari awal surah. */
@Serializable
data class ReaderDestination(val surah: Int, val ayah: Int = 0)

@Serializable
data object BookmarkDestination

/** Tab Quran di navigasi bawah. */
@Serializable
data object TilawahDestination

fun NavGraphBuilder.tilawahScreen(
    onContinueReading: (surah: Int, ayah: Int) -> Unit,
    onOpenSurahList: () -> Unit,
    onOpenBookmarks: () -> Unit,
) {
    composable<TilawahDestination> {
        TilawahRoute(
            onContinueReading = onContinueReading,
            onOpenSurahList = onOpenSurahList,
            onOpenBookmarks = onOpenBookmarks,
        )
    }
}

fun NavGraphBuilder.quranDownloadScreen(onFinished: () -> Unit) {
    composable<QuranDownloadDestination> { QuranDownloadRoute(onFinished = onFinished) }
}

fun NavGraphBuilder.surahListScreen(
    onBack: () -> Unit,
    onOpenSurah: (surah: Int, ayah: Int) -> Unit,
    onOpenBookmarks: () -> Unit,
) {
    composable<SurahListDestination> {
        SurahListRoute(onBack = onBack, onOpenSurah = onOpenSurah, onOpenBookmarks = onOpenBookmarks)
    }
}

fun NavGraphBuilder.readerScreen(onBack: () -> Unit, onOpenSurahList: () -> Unit) {
    composable<ReaderDestination> { entry ->
        val route = entry.toRoute<ReaderDestination>()
        ReaderRoute(
            surahNumber = route.surah,
            ayahNumber = route.ayah,
            onBack = onBack,
            onOpenSurahList = onOpenSurahList,
        )
    }
}

fun NavGraphBuilder.bookmarkScreen(onBack: () -> Unit, onOpenAyah: (surah: Int, ayah: Int) -> Unit) {
    composable<BookmarkDestination> { BookmarkRoute(onBack = onBack, onOpenAyah = onOpenAyah) }
}
