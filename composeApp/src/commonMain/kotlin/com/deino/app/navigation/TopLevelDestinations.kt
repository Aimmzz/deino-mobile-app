package com.deino.app.navigation

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import com.deino.core.designsystem.icon.DeinoIcons
import com.deino.feature.home.navigation.HomeDestination
import com.deino.feature.prayer.navigation.PrayerDestination
import com.deino.feature.profile.navigation.ProfileDestination
import com.deino.feature.target.navigation.TargetDestination
import com.deino.feature.quran.navigation.TilawahDestination
import kotlin.reflect.KClass


/** Lima tab navigasi bawah (Figma komponen "Bottom Nav"). */
enum class TopLevelDestination(val label: String, val icon: ImageVector, val route: Any, val routeClass: KClass<*>) {
    Home("Beranda", DeinoIcons.Home, HomeDestination, HomeDestination::class),
    Sholat("Sholat", DeinoIcons.Sholat, PrayerDestination, PrayerDestination::class),
    Quran("Quran", DeinoIcons.Quran, TilawahDestination, TilawahDestination::class),
    Target("Target", DeinoIcons.Target, TargetDestination, TargetDestination::class),
    Profile("Profil", DeinoIcons.Profile, ProfileDestination, ProfileDestination::class),
}

internal fun NavDestination?.topLevel(): TopLevelDestination? =
    TopLevelDestination.entries.firstOrNull { tab -> this?.hierarchy?.any { it.hasRoute(tab.routeClass) } == true }

@Composable
internal fun DeinoBottomBar(selected: TopLevelDestination, onSelect: (TopLevelDestination) -> Unit) {
    val colors = MaterialTheme.colorScheme
    Column {
        HorizontalDivider(color = colors.outlineVariant)
        NavigationBar(containerColor = colors.surfaceContainerLowest, tonalElevation = 0.dp) {
            TopLevelDestination.entries.forEach { tab ->
                val isSelected = tab == selected
                NavigationBarItem(
                    selected = isSelected,
                    onClick = { onSelect(tab) },
                    icon = { Icon(tab.icon, contentDescription = null) },
                    label = {
                        Text(tab.label, fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Bold)
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = colors.primary,
                        selectedTextColor = colors.primary,
                        indicatorColor = colors.primaryContainer,
                        unselectedIconColor = colors.onSurfaceVariant,
                        unselectedTextColor = colors.onSurfaceVariant,
                    ),
                )
            }
        }
    }
}
