package com.deino.feature.prayer.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.deino.feature.prayer.location.LocationRoute
import com.deino.feature.prayer.schedule.PrayerRoute
import kotlinx.serialization.Serializable

/** Tab Sholat di navigasi bawah. */
@Serializable
data object PrayerDestination

@Serializable
data object PrayerLocationDestination

fun NavGraphBuilder.prayerScreen(onChangeLocation: () -> Unit) {
    composable<PrayerDestination> { PrayerRoute(onChangeLocation = onChangeLocation) }
}

fun NavGraphBuilder.prayerLocationScreen(onBack: () -> Unit, onSaved: () -> Unit) {
    composable<PrayerLocationDestination> { LocationRoute(onBack = onBack, onSaved = onSaved) }
}

/** Langkah lokasi saat onboarding: layar yang sama, tapi setelah disimpan lanjut ke langkah berikutnya. */
@Serializable
data object OnboardingLocationDestination

fun NavGraphBuilder.onboardingLocationScreen(onBack: () -> Unit, onSaved: () -> Unit) {
    composable<OnboardingLocationDestination> { LocationRoute(onBack = onBack, onSaved = onSaved) }
}
