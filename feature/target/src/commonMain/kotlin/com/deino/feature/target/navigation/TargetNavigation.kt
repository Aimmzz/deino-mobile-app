package com.deino.feature.target.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.deino.feature.target.TargetRoute
import kotlinx.serialization.Serializable

/** Tab Target di navigasi bawah. */
@Serializable
data object TargetDestination

fun NavGraphBuilder.targetScreen() {
    composable<TargetDestination> { TargetRoute() }
}
