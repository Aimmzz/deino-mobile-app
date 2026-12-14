package com.deino.feature.quran.bookmark

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.deino.core.designsystem.icon.DeinoIcons
import com.deino.core.designsystem.theme.LabelColor
import com.deino.core.quran.domain.model.BookmarkDetail
import com.deino.feature.quran.common.LastReadCard
import com.deino.feature.quran.common.relativeDay
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun BookmarkRoute(
    onBack: () -> Unit,
    onOpenAyah: (surah: Int, ayah: Int) -> Unit,
    viewModel: BookmarkViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    BookmarkScreen(state, viewModel::selectLabel, viewModel::remove, onBack, onOpenAyah)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun BookmarkScreen(
    state: BookmarkUiState,
    onSelectLabel: (Long?) -> Unit,
    onRemove: (BookmarkDetail) -> Unit,
    onBack: () -> Unit,
    onOpenAyah: (surah: Int, ayah: Int) -> Unit,
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            Row(
                modifier = Modifier.fillMaxWidth().statusBarsPadding().padding(start = 4.dp, top = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBack) { Icon(DeinoIcons.ArrowLeft, contentDescription = "Kembali") }
                Text("Bookmark", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            }
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            state.lastRead?.let { lastRead ->
                item(key = "last-read") {
                    LastReadCard(lastRead, onClick = { onOpenAyah(lastRead.surahNumber, lastRead.ayahNumber) })
                }
            }
            item(key = "filters") {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterPill("Semua", selected = state.selectedLabelId == null) { onSelectLabel(null) }
                    state.labels.forEach { label ->
                        FilterPill(label.name, selected = state.selectedLabelId == label.id) { onSelectLabel(label.id) }
                    }
                }
            }
            if (!state.loading && state.bookmarks.isEmpty()) {
                item(key = "empty") {
                    Text(
                        "Belum ada bookmark. Ketuk ikon bookmark di samping ayat untuk menyimpannya di sini.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 16.dp),
                    )
                }
            }
            items(state.bookmarks, key = { "${it.surahNumber}-${it.ayahNumber}" }) { bookmark ->
                BookmarkCard(bookmark, onClick = { onOpenAyah(bookmark.surahNumber, bookmark.ayahNumber) }, onRemove = { onRemove(bookmark) })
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

@Composable
private fun BookmarkCard(bookmark: BookmarkDetail, onClick: () -> Unit, onRemove: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val labelColor = bookmark.label?.let { LabelColor.fromKey(it.colorKey).color } ?: colors.primary
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        color = colors.surfaceContainerLowest,
        border = BorderStroke(1.dp, colors.outlineVariant),
    ) {
        Row(
            modifier = Modifier.padding(start = 16.dp, top = 14.dp, bottom = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(DeinoIcons.BookmarkFilled, null, tint = labelColor, modifier = Modifier.size(20.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "${bookmark.surahName}, ayat ${bookmark.ayahNumber}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        relativeDay(bookmark.createdAtEpochMillis),
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant,
                    )
                }
                Text(
                    bookmark.translation,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                bookmark.label?.let { label ->
                    Surface(shape = CircleShape, color = colors.surfaceContainerHigh) {
                        Text(
                            label.name,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = colors.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        )
                    }
                }
            }
            IconButton(onClick = onRemove) {
                Icon(DeinoIcons.Trash, contentDescription = "Hapus bookmark", tint = colors.onSurfaceVariant, modifier = Modifier.size(18.dp))
            }
        }
    }
}
