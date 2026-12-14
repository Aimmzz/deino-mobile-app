package com.deino.feature.profile.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.deino.feature.profile.ProfileRoute
import kotlinx.serialization.Serializable

/** Tab Profil di navigasi bawah. */
@Serializable
data object ProfileDestination

fun NavGraphBuilder.profileScreen(onOpenLocation: () -> Unit) {
    composable<ProfileDestination> { ProfileRoute(onOpenLocation = onOpenLocation) }
}
