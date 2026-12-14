package com.deino.feature.target

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.deino.core.designsystem.component.DeinoButton
import com.deino.core.designsystem.icon.DeinoIcons
import com.deino.core.prayer.domain.Prayer
import com.deino.core.target.domain.IbadahKind
import com.deino.core.target.domain.TargetKind

/** Figma "Log ibadah (sheet)": catat sholat wajib dan ibadah sunnah hari ini. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun LogSheet(
    draft: LogDraft,
    onTogglePrayer: (Prayer) -> Unit,
    onToggleIbadah: (IbadahKind) -> Unit,
    onSave: () -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        Column(
            Modifier.verticalScroll(rememberScrollState()).navigationBarsPadding().padding(horizontal = 24.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("Catat ibadah hari ini", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold)
            SectionLabel("Sholat wajib")
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Prayer.entries.forEach { prayer ->
                    val done = prayer in draft.prayers
                    val enabled = prayer in draft.markable
                    Column(
                        Modifier.alpha(if (enabled || done) 1f else 0.45f).clickable(enabled = enabled) { onTogglePrayer(prayer) },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        if (done) {
                            Box(Modifier.size(52.dp).background(colors.primary, CircleShape), Alignment.Center) {
                                Icon(DeinoIcons.Check, contentDescription = null, tint = colors.onPrimary)
                            }
                        } else {
                            Box(Modifier.size(52.dp).border(2.dp, colors.outlineVariant, CircleShape))
                        }
                        Text(
                            prayer.label,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (done) FontWeight.Bold else FontWeight.Normal,
                            color = if (done) colors.primary else colors.onSurfaceVariant,
                        )
                    }
                }
            }
            if (draft.markable.size < Prayer.entries.size) {
                Text(
                    "Sholat yang belum masuk waktunya belum bisa dicentang.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
            }
            SectionLabel("Sunnah dan lainnya")
            Surface(
                shape = MaterialTheme.shapes.large,
                color = colors.surfaceContainerLowest,
                border = BorderStroke(1.dp, colors.outlineVariant),
            ) {
                Column {
                    IbadahKind.entries.forEachIndexed { i, kind ->
                        if (i > 0) HorizontalDivider(color = colors.outlineVariant)
                        Row(
                            Modifier.fillMaxWidth().clickable { onToggleIbadah(kind) }.padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            Icon(kind.icon(), contentDescription = null, tint = colors.primary, modifier = Modifier.size(22.dp))
                            Text(kind.label, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            Switch(checked = kind in draft.ibadah, onCheckedChange = { onToggleIbadah(kind) })
                        }
                    }
                    HorizontalDivider(color = colors.outlineVariant)
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Icon(DeinoIcons.Quran, contentDescription = null, tint = colors.primary, modifier = Modifier.size(22.dp))
                        Column(Modifier.weight(1f)) {
                            Text("Tilawah", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("Tercatat otomatis saat membaca", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                        }
                        Text("${draft.saved.tilawahPages} halaman", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    }
                }
            }
            val xp = draft.xpChange
            Row(Modifier.fillMaxWidth().padding(top = 4.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                Icon(DeinoIcons.Star, contentDescription = null, tint = colors.secondary, modifier = Modifier.size(18.dp))
                Text(
                    when {
                        xp > 0 -> " +$xp XP kalau disimpan"
                        xp < 0 -> " $xp XP kalau disimpan"
                        else -> " Belum ada perubahan"
                    },
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = colors.onSurfaceVariant,
                )
            }
            DeinoButton(text = "Simpan catatan", onClick = onSave, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
        }
    }
}

private fun IbadahKind.icon() = when (this) {
    IbadahKind.Dhuha -> DeinoIcons.Sun
    IbadahKind.Puasa -> DeinoIcons.Moon
    IbadahKind.DzikirPagi -> DeinoIcons.Leaf
}

@Composable
private fun SectionLabel(text: String) {
    Text(text, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

/** Pilihan jumlah untuk tiap jenis target; Puasa Senin-Kamis mengikuti kalender. */
private fun TargetKind.goalOptions(): List<Int> = when (this) {
    TargetKind.Khatam -> listOf(30, 60, 90, 180)
    TargetKind.Dhuha -> listOf(10, 15, 20, 30)
    TargetKind.DzikirPagi -> listOf(10, 20, 30)
    TargetKind.PuasaSeninKamis -> emptyList()
}

private fun TargetKind.goalLabel(goal: Int): String = when (this) {
    TargetKind.Khatam -> "$goal hari"
    else -> "$goal kali"
}

private fun TargetKind.description(): String = when (this) {
    TargetKind.Khatam -> "Progres juz diambil dari halaman yang kamu baca di tab Quran."
    TargetKind.Dhuha -> "Jumlah sholat Dhuha setiap bulan."
    TargetKind.PuasaSeninKamis -> "Puasa setiap Senin dan Kamis bulan ini."
    TargetKind.DzikirPagi -> "Jumlah dzikir pagi setiap bulan."
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
internal fun NewTargetSheet(
    existing: Set<TargetKind>,
    onCreate: (TargetKind, Int) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    var kind by remember { mutableStateOf<TargetKind?>(null) }
    var goal by remember { mutableStateOf<Int?>(null) }
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        Column(
            Modifier.verticalScroll(rememberScrollState()).navigationBarsPadding().padding(horizontal = 24.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("Target baru", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold)
            TargetKind.entries.forEach { option ->
                val selected = option == kind
                Surface(
                    onClick = {
                        kind = option
                        goal = option.goalOptions().getOrNull(option.goalOptions().size / 2)
                    },
                    shape = MaterialTheme.shapes.large,
                    color = if (selected) colors.primaryContainer else colors.surfaceContainerLowest,
                    border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) colors.primary else colors.outlineVariant),
                ) {
                    Row(
                        Modifier.fillMaxWidth().padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Icon(option.icon(), contentDescription = null, tint = colors.primary)
                        Column(Modifier.weight(1f)) {
                            Text(option.label, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(
                                if (option in existing) "Menggantikan target yang sedang berjalan." else option.description(),
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
            val selectedKind = kind
            if (selectedKind != null && selectedKind.goalOptions().isNotEmpty()) {
                Text(
                    if (selectedKind == TargetKind.Khatam) "Khatam dalam berapa hari?" else "Berapa kali sebulan?",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = colors.onSurfaceVariant,
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    selectedKind.goalOptions().forEach { option ->
                        val selected = option == goal
                        Surface(
                            onClick = { goal = option },
                            shape = CircleShape,
                            color = if (selected) colors.primary else colors.surfaceContainerLowest,
                            border = BorderStroke(1.dp, if (selected) colors.primary else colors.outlineVariant),
                        ) {
                            Text(
                                selectedKind.goalLabel(option),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (selected) colors.onPrimary else colors.onSurface,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                            )
                        }
                    }
                }
            }
            DeinoButton(
                text = "Buat target",
                onClick = { selectedKind?.let { onCreate(it, goal ?: 0) } },
                enabled = selectedKind != null && (goal != null || selectedKind.goalOptions().isEmpty()),
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
            )
            Spacer(Modifier.height(8.dp))
        }
    }
}
