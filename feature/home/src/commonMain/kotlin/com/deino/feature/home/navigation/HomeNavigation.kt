package com.deino.feature.home.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.deino.feature.home.presentation.HomeRoute
import kotlinx.serialization.Serializable

@Serializable
data object HomeDestination

fun NavGraphBuilder.homeScreen(
    onOpenQuranDownload: () -> Unit,
    onOpenQuran: () -> Unit,
    onContinueReading: (surah: Int, ayah: Int) -> Unit,
    onChooseLocation: () -> Unit,
    onOpenDoa: () -> Unit,
    onOpenQibla: () -> Unit,
    onOpenFasting: () -> Unit,
    onOpenLearn: () -> Unit,
) {
    composable<HomeDestination> {
        HomeRoute(
            onOpenQuranDownload = onOpenQuranDownload,
            onOpenQuran = onOpenQuran,
            onContinueReading = onContinueReading,
            onChooseLocation = onChooseLocation,
            onOpenDoa = onOpenDoa,
            onOpenQibla = onOpenQibla,
            onOpenFasting = onOpenFasting,
            onOpenLearn = onOpenLearn,
        )
    }
}
