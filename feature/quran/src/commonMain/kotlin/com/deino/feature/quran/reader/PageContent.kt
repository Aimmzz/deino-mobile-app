package com.deino.feature.quran.reader

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.deino.core.designsystem.component.DeinoProgressBar
import com.deino.core.quran.domain.model.Ayah
import com.deino.core.quran.domain.model.QuranConstants
import com.deino.core.quran.domain.model.Surah
import com.deino.feature.quran.common.ayahEndMarker
import kotlinx.coroutines.flow.Flow

/** Mode halaman: satu halaman mushaf per layar, digeser seperti mushaf (halaman berikutnya di kiri). */
@Composable
internal fun PageContent(
    state: ReaderUiState,
    onAction: (ReaderAction) -> Unit,
    pageAyahs: (Int) -> Flow<List<Ayah>>,
) {
    val pagerState = rememberPagerState(initialPage = state.currentPage - 1) { TOTAL_PAGES }
    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.settledPage }.collect { onAction(ReaderAction.PageChanged(it + 1)) }
    }
    Column(Modifier.fillMaxSize()) {
        HorizontalPager(
            state = pagerState,
            reverseLayout = true,
            beyondViewportPageCount = 1,
            key = { it },
            modifier = Modifier.weight(1f),
        ) { index ->
            MushafPage(
                page = index + 1,
                surahs = state.surahs,
                fontScale = state.fontScale,
                pageAyahs = pageAyahs,
                onAyahClick = { onAction(ReaderAction.OpenActions(it)) },
            )
        }
        Column(
            modifier = Modifier.padding(
                start = 20.dp,
                end = 20.dp,
                top = 8.dp,
                bottom = if (state.audio != null) 112.dp else 16.dp,
            ),
        ) {
            Row(Modifier.fillMaxWidth()) {
                Text(
                    "Geser untuk halaman berikutnya",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    "${state.currentPage} dari $TOTAL_PAGES",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.height(8.dp))
            DeinoProgressBar(progress = state.currentPage / TOTAL_PAGES.toFloat(), height = 4.dp)
        }
    }
}

@Composable
private fun MushafPage(
    page: Int,
    surahs: Map<Int, Surah>,
    fontScale: Float,
    pageAyahs: (Int) -> Flow<List<Ayah>>,
    onAyahClick: (Ayah) -> Unit,
) {
    val ayahs by remember(page) { pageAyahs(page) }.collectAsState(initial = null)
    Surface(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 8.dp),
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(2.dp, MaterialTheme.colorScheme.primaryContainer),
    ) {
        val loaded = ayahs
        when {
            loaded == null -> Box(contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            loaded.isEmpty() -> Box(Modifier.padding(24.dp), contentAlignment = Alignment.Center) {
                Text(
                    "Halaman ini belum diunduh. Unduhan Al-Qur'an masih berjalan.",
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            else -> Column(
                modifier = Modifier.verticalScroll(rememberScrollState()).padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                loaded.groupByConsecutiveSurah().forEach { group ->
                    val surah = surahs[group.first().surahNumber]
                    if (surah != null && group.first().ayahNumber == 1) {
                        SurahNameBanner(surah)
                        if (surah.showsBasmalahHeader) {
                            Text(
                                QuranConstants.BASMALAH,
                                style = ayatStyle(fontScale),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                    PageText(group, fontScale, onAyahClick)
                }
                Spacer(Modifier.height(8.dp))
                Box(
                    modifier = Modifier.size(36.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Surface(
                        shape = CircleShape,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(page.toString(), style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PageText(ayahs: List<Ayah>, fontScale: Float, onAyahClick: (Ayah) -> Unit) {
    val markerColor = MaterialTheme.colorScheme.primary
    val text = buildAnnotatedString {
        ayahs.forEach { ayah ->
            withLink(LinkAnnotation.Clickable(tag = "ayah-${ayah.ayahNumber}", styles = PlainLink) { onAyahClick(ayah) }) {
                append(ayah.textArabic)
            }
            append(" ")
            withStyle(SpanStyle(color = markerColor)) { append(ayahEndMarker(ayah.ayahNumber)) }
            append(" ")
        }
    }
    Text(
        text = text,
        style = ayatStyle(fontScale),
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth(),
    )
}

private fun List<Ayah>.groupByConsecutiveSurah(): List<List<Ayah>> {
    val groups = mutableListOf<MutableList<Ayah>>()
    forEach { ayah ->
        val last = groups.lastOrNull()
        if (last != null && last.first().surahNumber == ayah.surahNumber) last += ayah else groups += mutableListOf(ayah)
    }
    return groups
}

/** Ayahs are tappable, but they must read as Quran text, not as links. */
private val PlainLink = TextLinkStyles(style = SpanStyle())
