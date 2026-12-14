package com.deino.feature.qibla.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.deino.feature.qibla.QiblaRoute
import kotlinx.serialization.Serializable

@Serializable
data object QiblaDestination

fun NavGraphBuilder.qiblaScreen(onBack: () -> Unit, onChooseCity: () -> Unit) {
    composable<QiblaDestination> { QiblaRoute(onBack = onBack, onChooseCity = onChooseCity) }
}
