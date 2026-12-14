package com.deino.feature.quran.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.deino.feature.quran.download.QuranDownloadRoute
import kotlinx.serialization.Serializable

@Serializable
data object QuranDownloadDestination

fun NavGraphBuilder.quranDownloadScreen(onFinished: () -> Unit) {
    composable<QuranDownloadDestination> { QuranDownloadRoute(onFinished = onFinished) }
}
