package com.deino.feature.doa.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.deino.core.doa.domain.DzikirSet
import com.deino.feature.doa.detail.DoaDetailRoute
import com.deino.feature.doa.dzikir.DzikirRoute
import com.deino.feature.doa.list.DoaListRoute
import kotlinx.serialization.Serializable

@Serializable
data object DoaListDestination

@Serializable
data class DoaDetailDestination(val id: Int)

/** [set] adalah nama enum DzikirSet. */
@Serializable
data class DzikirDestination(val set: String)

fun NavGraphBuilder.doaScreens(onBack: () -> Unit, onOpenDoa: (Int) -> Unit, onStartDzikir: (DzikirSet) -> Unit) {
    composable<DoaListDestination> {
        DoaListRoute(onBack = onBack, onOpenDoa = onOpenDoa, onStartDzikir = onStartDzikir)
    }
    composable<DoaDetailDestination> { entry ->
        DoaDetailRoute(doaId = entry.toRoute<DoaDetailDestination>().id, onBack = onBack)
    }
    composable<DzikirDestination> { entry ->
        val set = DzikirSet.entries.firstOrNull { it.name == entry.toRoute<DzikirDestination>().set } ?: DzikirSet.AfterPrayer
        DzikirRoute(set = set, onBack = onBack)
    }
}
