package com.deino.feature.doa.list

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.deino.core.designsystem.component.DeinoButton
import com.deino.core.designsystem.component.DeinoButtonStyle
import com.deino.core.designsystem.component.DeinoMascot
import com.deino.core.designsystem.component.MascotPose
import com.deino.core.designsystem.icon.DeinoIcons
import com.deino.core.doa.domain.Doa
import com.deino.core.doa.domain.DoaCategory
import com.deino.core.doa.domain.DoaSyncState
import com.deino.core.doa.domain.DzikirSet
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun DoaListRoute(
    onBack: () -> Unit,
    onOpenDoa: (Int) -> Unit,
    onStartDzikir: (DzikirSet) -> Unit,
    viewModel: DoaListViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    DoaListScreen(
        state = state,
        onBack = onBack,
        onQueryChange = viewModel::setQuery,
        onFilter = viewModel::setFilter,
        onOpenDoa = onOpenDoa,
        onToggleFavorite = viewModel::toggleFavorite,
        onStartDzikir = onStartDzikir,
        onRetry = viewModel::retry,
    )
}

/** Figma "Doa dan Dzikir": cari, chip kategori, kartu dzikir setelah sholat, dan daftar doa. */
@Composable
internal fun DoaListScreen(
    state: DoaListUiState,
    onBack: () -> Unit,
    onQueryChange: (String) -> Unit,
    onFilter: (DoaFilter) -> Unit,
    onOpenDoa: (Int) -> Unit,
    onToggleFavorite: (Doa) -> Unit,
    onStartDzikir: (DzikirSet) -> Unit,
    onRetry: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Column(Modifier.fillMaxSize().statusBarsPadding().imePadding()) {
        Row(Modifier.padding(start = 4.dp, top = 8.dp, end = 16.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(DeinoIcons.ArrowLeft, contentDescription = "Kembali") }
            Text("Doa dan Dzikir", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
        }
        LazyColumn(
            contentPadding = PaddingValues(start = 24.dp, end = 24.dp, top = 8.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item {
                OutlinedTextField(
                    value = state.query,
                    onValueChange = onQueryChange,
                    placeholder = { Text("Cari doa, misal \"sebelum makan\"") },
                    leadingIcon = { Icon(DeinoIcons.Search, contentDescription = null) },
                    singleLine = true,
                    shape = MaterialTheme.shapes.large,
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedContainerColor = colors.surfaceContainerLowest,
                        focusedContainerColor = colors.surfaceContainerLowest,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            item {
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterPill("Semua", state.filter == DoaFilter.All) { onFilter(DoaFilter.All) }
                    FilterPill("Favorit", state.filter == DoaFilter.Favorites) { onFilter(DoaFilter.Favorites) }
                    DoaCategory.entries.forEach { category ->
                        val filter = DoaFilter.Category(category)
                        FilterPill(category.label, state.filter == filter) { onFilter(filter) }
                    }
                }
            }
            if (state.query.isBlank() && state.filter == DoaFilter.All) {
                item { DzikirCard(suggested = state.suggestedDzikir, onStart = onStartDzikir) }
            }
            when {
                state.isEmptyStore -> item { EmptyStore(state.sync, onRetry) }
                state.doas.isEmpty() -> item {
                    Text(
                        if (state.filter == DoaFilter.Favorites && state.query.isBlank()) {
                            "Belum ada doa favorit. Ketuk bintang pada doa untuk menyimpannya di sini."
                        } else {
                            "Doa tidak ditemukan. Coba kata lain."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 24.dp),
                    )
                }
                else -> {
                    item {
                        Text(
                            "${state.doas.size} doa",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(top = 8.dp),
                        )
                    }
                    items(state.doas, key = { it.id }) { doa ->
                        DoaRow(doa, onClick = { onOpenDoa(doa.id) }, onToggleFavorite = { onToggleFavorite(doa) })
                    }
                }
            }
        }
    }
}

@Composable
private fun FilterPill(text: String, selected: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(text, fontWeight = FontWeight.Bold) },
        shape = CircleShape,
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = colors.primaryContainer,
            selectedLabelColor = colors.onPrimaryContainer,
        ),
    )
}

@Composable
private fun DzikirCard(suggested: DzikirSet, onStart: (DzikirSet) -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(
        shape = MaterialTheme.shapes.extraLarge,
        color = colors.primaryContainer,
        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
    ) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(Modifier.size(44.dp).background(colors.surfaceContainerLowest, MaterialTheme.shapes.medium), Alignment.Center) {
                    Icon(DeinoIcons.Tasbih, contentDescription = null, tint = colors.primary)
                }
                Column(Modifier.weight(1f)) {
                    Text(suggested.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                    Text(
                        "${suggested.items.size} bacaan dengan penghitung",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onPrimaryContainer,
                    )
                }
            }
            DeinoButton(text = "Mulai dzikir", onClick = { onStart(suggested) }, modifier = Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DzikirSet.entries.filter { it != suggested }.forEach { other ->
                    Text(
                        other.title,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = colors.primary,
                        modifier = Modifier
                            .weight(1f)
                            .background(colors.surfaceContainerLowest, MaterialTheme.shapes.medium)
                            .clickable { onStart(other) }
                            .padding(vertical = 10.dp),
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}

@Composable
private fun DoaRow(doa: Doa, onClick: () -> Unit, onToggleFavorite: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        color = colors.surfaceContainerLowest,
        border = BorderStroke(1.dp, colors.outlineVariant),
    ) {
        Row(
            Modifier.padding(start = 14.dp, top = 10.dp, bottom = 10.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(Modifier.size(40.dp).background(colors.primaryContainer, MaterialTheme.shapes.medium), Alignment.Center) {
                Icon(DeinoIcons.Doa, contentDescription = null, tint = colors.primary, modifier = Modifier.size(22.dp))
            }
            Column(Modifier.weight(1f)) {
                Text(
                    doa.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    doa.category.label,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
            }
            IconButton(onClick = onToggleFavorite) {
                Icon(
                    if (doa.isFavorite) DeinoIcons.Star else DeinoIcons.StarOutline,
                    contentDescription = if (doa.isFavorite) "Hapus dari favorit" else "Jadikan favorit",
                    tint = if (doa.isFavorite) colors.secondary else colors.outline,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
    }
}

@Composable
private fun EmptyStore(sync: DoaSyncState, onRetry: () -> Unit) {
    Column(
        Modifier.fillMaxWidth().padding(vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (sync == DoaSyncState.Failed) {
            DeinoMascot(MascotPose.Sad, modifier = Modifier.size(110.dp))
            Text(
                "Daftar doa belum bisa diunduh. Periksa internet lalu coba lagi. Setelah sekali terunduh, doa bisa dibaca offline.",
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
            )
            DeinoButton(text = "Coba lagi", onClick = onRetry, style = DeinoButtonStyle.Outline)
        } else {
            CircularProgressIndicator()
            Text("Menyiapkan daftar doa...", style = MaterialTheme.typography.bodyMedium)
        }
    }
}
