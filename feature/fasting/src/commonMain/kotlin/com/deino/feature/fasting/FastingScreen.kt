package com.deino.feature.fasting

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.deino.core.designsystem.component.DeinoButton
import com.deino.core.designsystem.component.DeinoButtonStyle
import com.deino.core.designsystem.icon.DeinoIcons
import kotlinx.datetime.LocalTime
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun FastingRoute(onBack: () -> Unit, onChooseLocation: () -> Unit, viewModel: FastingViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    FastingScreen(
        state = state,
        onBack = onBack,
        onChooseLocation = onChooseLocation,
        onMeal = viewModel::selectMeal,
        onNextMenu = viewModel::nextMenu,
        onChoose = viewModel::choose,
        onLogFast = viewModel::logFastToday,
    )
}

/** Figma "Puasa dan menu": puasa Senin/Kamis berikutnya, waktunya, dan saran menu. */
@Composable
internal fun FastingScreen(
    state: FastingUiState,
    onBack: () -> Unit,
    onChooseLocation: () -> Unit,
    onMeal: (Meal) -> Unit,
    onNextMenu: () -> Unit,
    onChoose: (Int) -> Unit,
    onLogFast: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
        Row(Modifier.padding(start = 4.dp, top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(DeinoIcons.ArrowLeft, contentDescription = "Kembali") }
            Text("Puasa dan menu", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
        }
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 24.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            FastingCard(state, onChooseLocation)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Meal.entries.forEach { meal ->
                    FilterChip(
                        selected = state.meal == meal,
                        onClick = { onMeal(meal) },
                        label = { Text("Menu ${meal.label.lowercase()}", fontWeight = FontWeight.Bold) },
                        shape = CircleShape,
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = colors.primaryContainer,
                            selectedLabelColor = colors.onPrimaryContainer,
                        ),
                    )
                }
            }
            state.pick?.let { PickCard(it, onNextMenu) }
            Text("Alternatif", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            state.alternatives.forEachIndexed { i, menu -> AlternativeRow(menu, onClick = { onChoose(i + 1) }) }
            Text(
                "Saran menu bersifat umum. Sesuaikan dengan kebutuhan dan kondisi kesehatanmu.",
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
            )
        }
        if (state.isToday) {
            DeinoButton(
                text = if (state.fastedToday) "Puasa hari ini sudah tercatat" else "Catat puasa hari ini",
                onClick = onLogFast,
                enabled = !state.fastedToday,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 12.dp),
            )
        }
    }
}

@Composable
private fun FastingCard(state: FastingUiState, onChooseLocation: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(shape = MaterialTheme.shapes.extraLarge, color = colors.tertiaryContainer, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(Modifier.size(44.dp).background(colors.surfaceContainerLowest, MaterialTheme.shapes.medium), Alignment.Center) {
                    Icon(DeinoIcons.Moon, contentDescription = null, tint = colors.tertiary)
                }
                Column {
                    Text(state.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = colors.onTertiaryContainer)
                    Text(state.dayLabel, style = MaterialTheme.typography.bodyMedium, color = colors.onTertiaryContainer)
                }
            }
            val times = state.times
            if (times != null) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TimeBox("Imsak", times.imsak, Modifier.weight(1f))
                    TimeBox("Subuh", times.subuh, Modifier.weight(1f))
                    TimeBox("Maghrib", times.maghrib, Modifier.weight(1f))
                }
            } else if (!state.hasLocation) {
                TextButton(onClick = onChooseLocation) {
                    Text("Pilih lokasi untuk melihat waktu imsak dan berbuka", fontWeight = FontWeight.Bold)
                }
            } else {
                Text("Waktu imsak belum tersedia. Periksa internet.", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
private fun TimeBox(label: String, time: LocalTime, modifier: Modifier) {
    Column(
        modifier.background(MaterialTheme.colorScheme.surfaceContainerLowest, MaterialTheme.shapes.medium).padding(vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(
            "${time.hour.toString().padStart(2, '0')}.${time.minute.toString().padStart(2, '0')}",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.ExtraBold,
        )
    }
}

@Composable
private fun PickCard(menu: Menu, onNextMenu: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(
        shape = MaterialTheme.shapes.extraLarge,
        color = colors.surfaceContainerLowest,
        border = BorderStroke(2.dp, colors.primary),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(DeinoIcons.Bowl, contentDescription = null, tint = colors.primary, modifier = Modifier.size(20.dp))
                Text("Pilihan Deino", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.ExtraBold, color = colors.primary)
            }
            Text(menu.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
            Text(menu.reason, style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                menu.tags.forEach { tag ->
                    Text(
                        tag,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.onSecondaryContainer,
                        modifier = Modifier.background(colors.secondaryContainer, RoundedCornerShape(percent = 50)).padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }
            DeinoButton(text = "Ganti menu", onClick = onNextMenu, style = DeinoButtonStyle.Outline, modifier = Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun AlternativeRow(menu: Menu, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        color = colors.surfaceContainerLowest,
        border = BorderStroke(1.dp, colors.outlineVariant),
    ) {
        Row(
            Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(Modifier.size(40.dp).background(colors.primaryContainer, MaterialTheme.shapes.medium), Alignment.Center) {
                Icon(DeinoIcons.Bowl, contentDescription = null, tint = colors.primary, modifier = Modifier.size(22.dp))
            }
            Column(Modifier.weight(1f)) {
                Text(menu.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(menu.subtitle, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
            }
            Icon(DeinoIcons.ArrowRight, contentDescription = "Pilih", tint = colors.outline, modifier = Modifier.size(18.dp))
        }
    }
}
