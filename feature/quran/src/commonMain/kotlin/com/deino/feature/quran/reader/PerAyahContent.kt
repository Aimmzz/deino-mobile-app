package com.deino.feature.quran.reader

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.deino.core.designsystem.icon.DeinoIcons
import com.deino.core.designsystem.theme.DeinoTheme
import com.deino.core.designsystem.theme.LabelColor
import com.deino.core.quran.domain.model.Ayah
import com.deino.core.quran.domain.model.LastRead
import com.deino.core.quran.domain.model.QuranConstants
import com.deino.core.quran.domain.model.Surah
import com.deino.feature.quran.common.ayahEndMarker
import com.deino.feature.quran.common.relativeDayTime
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull

private const val AYAH_KEY_PREFIX = "ayah-"

@Composable
internal fun PerAyahContent(state: ReaderUiState, onAction: (ReaderAction) -> Unit) {
    val listState = rememberLazyListState()
    val surah = state.surah
    val ayahsMatchSurah = surah != null && state.ayahs.firstOrNull()?.surahNumber == surah.number

    // Laporkan ayat paling atas yang terlihat, untuk subjudul dan penyimpanan posisi baca.
    LaunchedEffect(listState) {
        snapshotFlow {
            listState.layoutInfo.visibleItemsInfo
                .firstOrNull { (it.key as? String)?.startsWith(AYAH_KEY_PREFIX) == true }
                ?.key as? String
        }
            .filterNotNull()
            .distinctUntilChanged()
            .collect { key -> onAction(ReaderAction.VisibleAyahChanged(key.substringAfterLast('-').toInt())) }
    }

    LaunchedEffect(state.pendingScroll, ayahsMatchSurah, state.ayahs.size) {
        val target = state.pendingScroll ?: return@LaunchedEffect
        if (!ayahsMatchSurah || surah?.number != target.surahNumber) return@LaunchedEffect
        val index = state.ayahs.indexOfFirst { it.ayahNumber == target.ayahNumber }
        if (index >= 0) {
            val headerCount = (if (state.lastReadBanner != null) 1 else 0) + 1
            listState.animateScrollToItem(index + headerCount)
        }
        onAction(ReaderAction.ScrollHandled)
    }

    LazyColumn(
        state = listState,
        contentPadding = PaddingValues(bottom = if (state.audio != null) 120.dp else 24.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        state.lastReadBanner?.let { lastRead ->
            item(key = "last-read") {
                LastReadBanner(lastRead, onClick = { onAction(ReaderAction.JumpToLastRead) })
            }
        }
        if (surah != null) {
            item(key = "header-${surah.number}") { SurahHeader(surah, state.fontScale) }
        }
        if (ayahsMatchSurah) {
            items(state.ayahs, key = { "$AYAH_KEY_PREFIX${it.surahNumber}-${it.ayahNumber}" }) { ayah ->
                val bookmark = state.bookmarks[ayah.ayahNumber]
                val labelColor = bookmark?.labelId
                    ?.let { id -> state.labels.firstOrNull { it.id == id } }
                    ?.let { LabelColor.fromKey(it.colorKey).color }
                AyahRow(
                    ayah = ayah,
                    fontScale = state.fontScale,
                    isBookmarked = bookmark != null,
                    bookmarkColor = labelColor ?: MaterialTheme.colorScheme.primary,
                    isLastRead = state.lastReadBanner?.ayahNumber == ayah.ayahNumber,
                    isPlaying = state.audio?.let { it.surahNumber == ayah.surahNumber && it.ayahNumber == ayah.ayahNumber } == true,
                    onAction = onAction,
                )
            }
        }
    }
}

@Composable
private fun LastReadBanner(lastRead: LastRead, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.secondaryContainer,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(
                DeinoIcons.BookmarkFilled,
                contentDescription = null,
                tint = DeinoTheme.colors.xp,
                modifier = Modifier.size(20.dp),
            )
            Text(
                text = "Terakhir dibaca: ayat ${lastRead.ayahNumber}, ${relativeDayTime(lastRead.savedAtEpochMillis)}",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
            )
        }
    }
}

@Composable
private fun SurahHeader(surah: Surah, fontScale: Float) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        SurahNameBanner(surah)
        Text(
            text = "${surah.translation} · ${surah.ayahCount} ayat · ${surah.revelation}",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 8.dp),
            textAlign = TextAlign.Center,
        )
        if (surah.showsBasmalahHeader) {
            Text(
                text = QuranConstants.BASMALAH,
                style = ayatStyle(fontScale),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
            )
        }
    }
}

/** Kotak nama surah berhuruf Arab, dipakai di mode per ayat dan mode halaman. */
@Composable
internal fun SurahNameBanner(surah: Surah, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.primaryContainer,
    ) {
        Text(
            text = "سُورَةُ ${surah.nameArabic}".trim(),
            style = DeinoTheme.textStyles.ayat.copy(fontSize = DeinoTheme.textStyles.ayat.fontSize * 0.85f),
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(vertical = 8.dp),
        )
    }
}

@Composable
private fun AyahRow(
    ayah: Ayah,
    fontScale: Float,
    isBookmarked: Boolean,
    bookmarkColor: Color,
    isLastRead: Boolean,
    isPlaying: Boolean,
    onAction: (ReaderAction) -> Unit,
) {
    val markerColor = MaterialTheme.colorScheme.primary
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(if (isPlaying) MaterialTheme.colorScheme.primaryContainer else Color.Transparent)
            .clickable { onAction(ReaderAction.OpenActions(ayah)) }
            .padding(start = 20.dp, end = 8.dp, top = 12.dp, bottom = 16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            AyahNumberBadge(ayah.ayahNumber, highlighted = isLastRead)
            Spacer(Modifier.weight(1f))
            IconButton(onClick = { onAction(ReaderAction.Play(ayah)) }) {
                Icon(
                    DeinoIcons.Play,
                    contentDescription = "Putar ayat ${ayah.ayahNumber}",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp),
                )
            }
            IconButton(onClick = { onAction(ReaderAction.ToggleBookmark(ayah)) }) {
                Icon(
                    if (isBookmarked) DeinoIcons.BookmarkFilled else DeinoIcons.Bookmark,
                    contentDescription = if (isBookmarked) "Hapus bookmark" else "Bookmark ayat ${ayah.ayahNumber}",
                    tint = if (isBookmarked) bookmarkColor else MaterialTheme.colorScheme.outline,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
        Spacer(Modifier.height(16.dp))
        Text(
            text = buildAnnotatedString {
                append(ayah.textArabic)
                append(" ")
                withStyle(SpanStyle(color = markerColor)) { append(ayahEndMarker(ayah.ayahNumber)) }
            },
            style = ayatStyle(fontScale),
            modifier = Modifier.fillMaxWidth().padding(end = 12.dp),
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = ayah.translation,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(end = 12.dp),
        )
    }
    HorizontalDivider(
        modifier = Modifier.padding(horizontal = 20.dp),
        color = MaterialTheme.colorScheme.outlineVariant,
    )
}

@Composable
internal fun ayatStyle(fontScale: Float): TextStyle {
    val base = DeinoTheme.textStyles.ayat
    return base.copy(
        fontSize = base.fontSize * fontScale,
        lineHeight = base.lineHeight * fontScale,
        color = MaterialTheme.colorScheme.onSurface,
    )
}
