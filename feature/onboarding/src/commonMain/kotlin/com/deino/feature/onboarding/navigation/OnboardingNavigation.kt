package com.deino.feature.onboarding.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.deino.feature.onboarding.TilawahQuizRoute
import com.deino.feature.onboarding.WelcomeScreen
import kotlinx.serialization.Serializable

@Serializable
data object OnboardingDestination

@Serializable
data object TilawahQuizDestination

fun NavGraphBuilder.onboardingScreens(onStart: () -> Unit, onBack: () -> Unit, onFinished: () -> Unit) {
    composable<OnboardingDestination> { WelcomeScreen(onStart = onStart) }
    composable<TilawahQuizDestination> { TilawahQuizRoute(onBack = onBack, onFinished = onFinished) }
}
