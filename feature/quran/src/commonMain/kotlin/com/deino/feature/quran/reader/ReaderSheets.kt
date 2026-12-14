package com.deino.feature.quran.reader

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.deino.core.designsystem.component.DeinoButton
import com.deino.core.designsystem.component.DeinoMascot
import com.deino.core.designsystem.component.MascotPose
import com.deino.core.designsystem.icon.DeinoIcons
import com.deino.core.designsystem.theme.LabelColor
import com.deino.core.quran.domain.model.Ayah
import com.deino.core.quran.domain.model.BookmarkLabel
import com.deino.core.quran.domain.model.QuranConstants

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ReaderSheets(state: ReaderUiState, onAction: (ReaderAction) -> Unit) {
    val sheet = state.sheet ?: return
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = sheet !is ReaderSheet.TafsirSheet)
    ModalBottomSheet(
        onDismissRequest = { onAction(ReaderAction.DismissSheet) },
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Box(Modifier.navigationBarsPadding()) {
            when (sheet) {
                is ReaderSheet.Actions -> ActionsSheet(sheet.ayah, state, onAction)
                is ReaderSheet.TafsirSheet -> TafsirSheetContent(sheet, onAction)
                ReaderSheet.FontSize -> FontSizeSheet(state.fontScale, onAction)
            }
        }
    }
}

@Composable
private fun SheetTitle(text: String, onClose: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(start = 24.dp, end = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
        IconButton(onClick = onClose) { Icon(DeinoIcons.Close, contentDescription = "Tutup") }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ActionsSheet(ayah: Ayah, state: ReaderUiState, onAction: (ReaderAction) -> Unit) {
    val surahName = state.surahs[ayah.surahNumber]?.nameLatin.orEmpty()
    val bookmark = state.bookmarks[ayah.ayahNumber]
    var showNewLabel by remember { mutableStateOf(false) }

    Column(Modifier.padding(bottom = 24.dp)) {
        SheetTitle("$surahName, ayat ${ayah.ayahNumber}") { onAction(ReaderAction.DismissSheet) }
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            SheetAction(
                icon = if (bookmark != null) DeinoIcons.BookmarkFilled else DeinoIcons.Bookmark,
                label = "Bookmark",
                selected = bookmark != null,
            ) { onAction(ReaderAction.ToggleBookmark(ayah)) }
            SheetAction(DeinoIcons.Play, "Putar") { onAction(ReaderAction.Play(ayah)) }
            SheetAction(DeinoIcons.Quran, "Tafsir") { onAction(ReaderAction.OpenTafsir(ayah)) }
            SheetAction(DeinoIcons.Copy, "Salin") { onAction(ReaderAction.Copy(ayah)) }
            SheetAction(DeinoIcons.Share, "Bagikan") { onAction(ReaderAction.Share(ayah)) }
        }
        Text(
            "Simpan ke label",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
        )
        FlowRow(
            modifier = Modifier.padding(horizontal = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            state.labels.forEach { label ->
                LabelChip(label, selected = bookmark?.labelId == label.id) {
                    onAction(ReaderAction.SelectLabel(ayah, label.id))
                }
            }
            NewLabelChip { showNewLabel = true }
        }
        Row(
            modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(DeinoIcons.Info, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
            Text(
                "Posisi terakhir dibaca tersimpan otomatis, tanpa perlu bookmark.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }

    if (showNewLabel) {
        NewLabelDialog(
            onDismiss = { showNewLabel = false },
            onSave = { name, color ->
                showNewLabel = false
                onAction(ReaderAction.CreateLabel(ayah, name, color.key))
            },
        )
    }
}

@Composable
private fun SheetAction(icon: ImageVector, label: String, selected: Boolean = false, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = Modifier.clip(MaterialTheme.shapes.medium).clickable(onClick = onClick).padding(4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = if (selected) colors.primary else colors.surfaceContainerLowest,
            border = if (selected) null else BorderStroke(1.dp, colors.outlineVariant),
            modifier = Modifier.size(52.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = if (selected) colors.onPrimary else colors.primary, modifier = Modifier.size(22.dp))
            }
        }
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = if (selected) colors.primary else colors.onSurfaceVariant,
        )
    }
}

@Composable
internal fun LabelDot(colorKey: String, modifier: Modifier = Modifier) {
    Box(modifier.size(10.dp).clip(CircleShape).background(LabelColor.fromKey(colorKey).color))
}

@Composable
private fun LabelChip(label: BookmarkLabel, selected: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = if (selected) colors.primaryContainer else colors.surfaceContainerLowest,
        border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) colors.primary else colors.outlineVariant),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            LabelDot(label.colorKey)
            Text(
                label.name,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = if (selected) colors.onPrimaryContainer else colors.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun NewLabelChip(onClick: () -> Unit) {
    val outline = MaterialTheme.colorScheme.outline
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .drawBehind {
                drawRoundRect(
                    color = outline,
                    cornerRadius = CornerRadius(size.height / 2),
                    style = Stroke(width = 1.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f))),
                )
            }
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Icon(DeinoIcons.Plus, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
        Text(
            "Label baru",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun NewLabelDialog(onDismiss: () -> Unit, onSave: (String, LabelColor) -> Unit) {
    var name by remember { mutableStateOf("") }
    var color by remember { mutableStateOf(LabelColor.Orange) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Label baru") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { if (it.length <= 24) name = it },
                    label = { Text("Nama label") },
                    singleLine = true,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    LabelColor.entries.forEach { option ->
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(option.color)
                                .then(
                                    if (option == color) {
                                        Modifier.border(3.dp, MaterialTheme.colorScheme.onSurface, CircleShape)
                                    } else {
                                        Modifier
                                    },
                                )
                                .clickable { color = option },
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(name, color) }, enabled = name.isNotBlank()) { Text("Simpan") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } },
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TafsirSheetContent(sheet: ReaderSheet.TafsirSheet, onAction: (ReaderAction) -> Unit) {
    val colors = MaterialTheme.colorScheme
    Column(Modifier.padding(bottom = 24.dp)) {
        SheetTitle("Tafsir ayat ${sheet.ayah.ayahNumber}") { onAction(ReaderAction.DismissSheet) }
        FlowRow(
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            TafsirSource.entries.forEach { source ->
                val selected = source == sheet.source
                FilterChip(
                    selected = selected,
                    onClick = { onAction(ReaderAction.SelectTafsirSource(source)) },
                    label = { Text(source.title, fontWeight = FontWeight.Bold) },
                    leadingIcon = if (selected) {
                        { Icon(DeinoIcons.Check, null, modifier = Modifier.size(16.dp)) }
                    } else {
                        null
                    },
                    shape = CircleShape,
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = colors.secondaryContainer,
                        selectedLabelColor = colors.onSecondaryContainer,
                        selectedLeadingIconColor = colors.onSecondaryContainer,
                    ),
                )
            }
        }
        when (val content = sheet.content) {
            TafsirContent.Loading -> Box(Modifier.fillMaxWidth().height(220.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            is TafsirContent.Loaded -> {
                val text = when (sheet.source) {
                    TafsirSource.Kemenag -> content.tafsir.kemenag
                    TafsirSource.QuraishShihab -> content.tafsir.quraishShihab
                    TafsirSource.Jalalayn -> content.tafsir.jalalayn
                }.ifBlank { "Tafsir dari sumber ini belum tersedia untuk ayat ini." }
                Surface(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 8.dp),
                    shape = MaterialTheme.shapes.large,
                    color = colors.surfaceContainerLowest,
                ) {
                    Text(
                        text,
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.heightIn(max = 460.dp).verticalScroll(rememberScrollState()).padding(16.dp),
                    )
                }
                Row(
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(DeinoIcons.Cloud, null, tint = colors.onSurfaceVariant, modifier = Modifier.size(16.dp))
                    Text(
                        "Tafsir dimuat dari internet dan tidak disimpan di HP.",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant,
                    )
                }
            }
            TafsirContent.Offline, TafsirContent.ServerBusy, TafsirContent.Failed -> {
                val (title, body) = when (content) {
                    TafsirContent.Offline -> "Tafsir butuh internet" to
                        "Sambungkan Wi-Fi atau data seluler, lalu coba lagi. Teks Arab dan terjemah tetap bisa kamu baca."
                    TafsirContent.ServerBusy -> "Server lagi istirahat sebentar" to
                        "Coba lagi sebentar lagi. Teks Arab dan terjemah tetap bisa kamu baca."
                    else -> "Tafsir gagal dimuat" to "Coba lagi sebentar lagi."
                }
                Column(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    DeinoMascot(MascotPose.Sad, modifier = Modifier.size(120.dp))
                    Text(
                        title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                    Text(
                        body,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 4.dp, bottom = 16.dp),
                    )
                    DeinoButton(
                        text = "Coba lagi",
                        onClick = { onAction(ReaderAction.RetryTafsir) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}

@Composable
private fun FontSizeSheet(current: Float, onAction: (ReaderAction) -> Unit) {
    var scale by remember { mutableFloatStateOf(current) }
    Column(Modifier.padding(bottom = 32.dp)) {
        SheetTitle("Ukuran huruf Arab") { onAction(ReaderAction.DismissSheet) }
        Text(
            QuranConstants.BASMALAH,
            style = ayatStyle(scale),
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 16.dp),
        )
        Row(
            modifier = Modifier.padding(horizontal = 24.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("A", style = MaterialTheme.typography.labelLarge)
            Slider(
                value = scale,
                onValueChange = { scale = it },
                onValueChangeFinished = { onAction(ReaderAction.SetFontScale(scale)) },
                valueRange = 0.8f..1.6f,
                steps = 7,
                modifier = Modifier.weight(1f),
            )
            Text("A", style = MaterialTheme.typography.headlineSmall)
        }
        Spacer(Modifier.height(8.dp))
    }
}
