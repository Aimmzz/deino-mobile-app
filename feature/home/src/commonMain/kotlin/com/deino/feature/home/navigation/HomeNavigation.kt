package com.deino.feature.home.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.deino.feature.home.presentation.HomeRoute
import kotlinx.serialization.Serializable

@Serializable
data object HomeDestination

fun NavGraphBuilder.homeScreen(onOpenQuranDownload: () -> Unit) {
    composable<HomeDestination> { HomeRoute(onOpenQuranDownload = onOpenQuranDownload) }
}
