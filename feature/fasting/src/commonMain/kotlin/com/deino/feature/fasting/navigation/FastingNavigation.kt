package com.deino.feature.fasting.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.deino.feature.fasting.FastingRoute
import kotlinx.serialization.Serializable

@Serializable
data object FastingDestination

fun NavGraphBuilder.fastingScreen(onBack: () -> Unit, onChooseLocation: () -> Unit) {
    composable<FastingDestination> { FastingRoute(onBack = onBack, onChooseLocation = onChooseLocation) }
}
