package com.deino.app.navigation

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.deino.feature.doa.navigation.DoaDetailDestination
import com.deino.feature.doa.navigation.DoaListDestination
import com.deino.feature.doa.navigation.DzikirDestination
import com.deino.feature.doa.navigation.doaScreens
import com.deino.feature.fasting.navigation.FastingDestination
import com.deino.feature.fasting.navigation.fastingScreen
import com.deino.feature.home.navigation.HomeDestination
import com.deino.feature.learn.navigation.LearnDestination
import com.deino.feature.learn.navigation.LearnTopicDestination
import com.deino.feature.learn.navigation.LessonDestination
import com.deino.feature.learn.navigation.learnScreens
import com.deino.feature.home.navigation.homeScreen
import com.deino.feature.onboarding.navigation.OnboardingDestination
import com.deino.feature.onboarding.navigation.TilawahQuizDestination
import com.deino.feature.onboarding.navigation.onboardingScreens
import com.deino.feature.prayer.navigation.OnboardingLocationDestination
import com.deino.feature.prayer.navigation.PrayerLocationDestination
import com.deino.feature.prayer.navigation.onboardingLocationScreen
import com.deino.feature.qibla.navigation.QiblaDestination
import com.deino.feature.qibla.navigation.qiblaScreen
import com.deino.feature.prayer.navigation.prayerLocationScreen
import com.deino.feature.prayer.navigation.prayerScreen
import com.deino.feature.quran.navigation.BookmarkDestination
import com.deino.feature.profile.navigation.profileScreen
import com.deino.feature.target.navigation.targetScreen
import com.deino.feature.quran.navigation.QuranDownloadDestination
import com.deino.feature.quran.navigation.ReaderDestination
import com.deino.feature.quran.navigation.SurahListDestination
import com.deino.feature.quran.navigation.bookmarkScreen
import com.deino.feature.quran.navigation.quranDownloadScreen
import com.deino.feature.quran.navigation.readerScreen
import com.deino.feature.quran.navigation.surahListScreen
import com.deino.feature.quran.navigation.tilawahScreen

/** Root navigasi. Perpindahan antar fitur hanya diatur di sini, fitur tidak saling bergantung. */
@Composable
fun DeinoNavHost(startDestination: Any, modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentTab = backStackEntry?.destination.topLevel()
    Scaffold(
        modifier = modifier,
        // Tiap layar mengatur inset atasnya sendiri; Scaffold ini hanya memberi ruang untuk navigasi bawah.
        contentWindowInsets = WindowInsets(0),
        bottomBar = {
            if (currentTab != null) DeinoBottomBar(selected = currentTab, onSelect = navController::openTab)
        },
    ) { padding ->
        DeinoNavGraph(navController, startDestination, Modifier.padding(padding).consumeWindowInsets(padding))
    }
}

@Composable
private fun DeinoNavGraph(navController: NavHostController, startDestination: Any, modifier: Modifier) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier,
    ) {
        tilawahScreen(
            onContinueReading = navController::openReader,
            onOpenSurahList = { navController.navigate(SurahListDestination) { launchSingleTop = true } },
            onOpenBookmarks = { navController.navigate(BookmarkDestination) { launchSingleTop = true } },
        )
        prayerScreen(
            onChangeLocation = { navController.navigate(PrayerLocationDestination) { launchSingleTop = true } },
        )
        prayerLocationScreen(onBack = navController::popBackStack, onSaved = navController::popBackStack)
        onboardingScreens(
            onStart = { navController.navigate(OnboardingLocationDestination) { launchSingleTop = true } },
            onBack = { navController.popBackStack() },
            onFinished = {
                // Unduhan Al-Qur'an tetap berjalan di latar; progresnya terlihat di Beranda.
                navController.navigate(HomeDestination) { popUpTo<OnboardingDestination> { inclusive = true } }
            },
        )
        onboardingLocationScreen(
            onBack = { navController.popBackStack() },
            onSaved = { navController.navigate(TilawahQuizDestination) { launchSingleTop = true } },
        )
        targetScreen()
        profileScreen(
            onOpenLocation = { navController.navigate(PrayerLocationDestination) { launchSingleTop = true } },
        )
        homeScreen(
            onOpenQuranDownload = { navController.navigate(QuranDownloadDestination) { launchSingleTop = true } },
            onOpenQuran = { navController.navigate(SurahListDestination) { launchSingleTop = true } },
            onContinueReading = navController::openReader,
            onChooseLocation = { navController.navigate(PrayerLocationDestination) { launchSingleTop = true } },
            onOpenDoa = { navController.navigate(DoaListDestination) { launchSingleTop = true } },
            onOpenQibla = { navController.navigate(QiblaDestination) { launchSingleTop = true } },
            onOpenFasting = { navController.navigate(FastingDestination) { launchSingleTop = true } },
            onOpenLearn = { navController.navigate(LearnDestination) { launchSingleTop = true } },
        )
        fastingScreen(
            onBack = { navController.popBackStack() },
            onChooseLocation = { navController.navigate(PrayerLocationDestination) { launchSingleTop = true } },
        )
        learnScreens(
            onBack = { navController.popBackStack() },
            onOpenTopic = { id -> navController.navigate(LearnTopicDestination(id)) },
            onOpenLesson = { id -> navController.navigate(LessonDestination(id)) },
            // Pelajaran berikutnya menggantikan yang sekarang agar tombol kembali langsung ke daftar.
            onNextLesson = { id ->
                navController.navigate(LessonDestination(id)) { popUpTo<LessonDestination> { inclusive = true } }
            },
        )
        doaScreens(
            onBack = { navController.popBackStack() },
            onOpenDoa = { id -> navController.navigate(DoaDetailDestination(id)) },
            onStartDzikir = { set -> navController.navigate(DzikirDestination(set.name)) { launchSingleTop = true } },
        )
        qiblaScreen(
            onBack = { navController.popBackStack() },
            onChooseCity = { navController.navigate(PrayerLocationDestination) { launchSingleTop = true } },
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

/** Pindah tab: tumpukan tiap tab disimpan, Beranda selalu jadi dasar. */
private fun NavHostController.openTab(tab: TopLevelDestination) {
    navigate(tab.route) {
        popUpTo<HomeDestination> { saveState = true }
        launchSingleTop = true
        restoreState = true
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
