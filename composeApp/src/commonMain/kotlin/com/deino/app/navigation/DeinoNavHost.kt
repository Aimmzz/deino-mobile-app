package com.deino.app.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.deino.feature.home.navigation.HomeDestination
import com.deino.feature.home.navigation.homeScreen
import com.deino.feature.quran.navigation.BookmarkDestination
import com.deino.feature.quran.navigation.QuranDownloadDestination
import com.deino.feature.quran.navigation.ReaderDestination
import com.deino.feature.quran.navigation.SurahListDestination
import com.deino.feature.quran.navigation.bookmarkScreen
import com.deino.feature.quran.navigation.quranDownloadScreen
import com.deino.feature.quran.navigation.readerScreen
import com.deino.feature.quran.navigation.surahListScreen

/** Root navigasi. Perpindahan antar fitur hanya diatur di sini, fitur tidak saling bergantung. */
@Composable
fun DeinoNavHost(startDestination: Any, modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier,
    ) {
        homeScreen(
            onOpenQuranDownload = { navController.navigate(QuranDownloadDestination) { launchSingleTop = true } },
            onOpenQuran = { navController.navigate(SurahListDestination) { launchSingleTop = true } },
            onContinueReading = navController::openReader,
        )
        quranDownloadScreen(
            onFinished = {
                // Dibuka dari Beranda: kembali. Dibuka sebagai layar pertama: ganti dengan Beranda.
                if (!navController.popBackStack(HomeDestination, inclusive = false)) {
                    navController.navigate(HomeDestination) {
                        popUpTo(QuranDownloadDestination) { inclusive = true }
                    }
                }
            },
        )
        surahListScreen(
            onBack = navController::popBackStack,
            onOpenSurah = navController::openReader,
            onOpenBookmarks = { navController.navigate(BookmarkDestination) { launchSingleTop = true } },
        )
        readerScreen(
            onBack = navController::popBackStack,
            onOpenSurahList = {
                val previous = navController.previousBackStackEntry?.destination
                if (previous?.route == SurahListDestination::class.qualifiedName) {
                    navController.popBackStack()
                } else {
                    navController.navigate(SurahListDestination) { launchSingleTop = true }
                }
            },
        )
        bookmarkScreen(
            onBack = navController::popBackStack,
            onOpenAyah = navController::openReader,
        )
    }
}

/** Hanya satu layar baca di tumpukan: layar baca sebelumnya diganti. */
private fun NavHostController.openReader(surah: Int, ayah: Int) {
    val current = currentBackStackEntry
    val isReader = current?.destination?.route?.startsWith(ReaderDestination::class.qualifiedName.orEmpty()) == true
    if (isReader && current.toRoute<ReaderDestination>().let { it.surah == surah && it.ayah == ayah }) return
    navigate(ReaderDestination(surah, ayah)) {
        launchSingleTop = true
        popUpTo<ReaderDestination> { inclusive = true }
    }
}
