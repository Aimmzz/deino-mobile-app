package com.deino.app.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import com.deino.feature.home.navigation.HomeDestination
import com.deino.feature.home.navigation.homeScreen
import com.deino.feature.quran.navigation.QuranDownloadDestination
import com.deino.feature.quran.navigation.quranDownloadScreen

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
    }
}
