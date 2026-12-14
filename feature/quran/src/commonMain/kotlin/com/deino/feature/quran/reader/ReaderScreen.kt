package com.deino.feature.quran.reader

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.deino.core.datastore.QuranReaderMode
import com.deino.core.designsystem.icon.DeinoIcons
import com.deino.core.quran.domain.model.Ayah
import kotlinx.coroutines.flow.Flow
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun ReaderRoute(
    surahNumber: Int,
    ayahNumber: Int,
    onBack: () -> Unit,
    onOpenSurahList: () -> Unit,
    viewModel: ReaderViewModel = koinViewModel(
        key = "reader-$surahNumber-$ayahNumber",
        parameters = { parametersOf(surahNumber, ayahNumber) },
    ),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is ReaderEffect.Message -> snackbar.showSnackbar(effect.text)
            }
        }
    }
    ReaderScreen(
        state = state,
        snackbar = snackbar,
        onAction = viewModel::onAction,
        pageAyahs = viewModel::pageAyahs,
        onBack = onBack,
        onOpenSurahList = onOpenSurahList,
    )
}

@Composable
internal fun ReaderScreen(
    state: ReaderUiState,
    snackbar: SnackbarHostState,
    onAction: (ReaderAction) -> Unit,
    pageAyahs: (Int) -> Flow<List<Ayah>>,
    onBack: () -> Unit,
    onOpenSurahList: () -> Unit,
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        snackbarHost = { SnackbarHost(snackbar) },
        topBar = {
            Column(Modifier.background(MaterialTheme.colorScheme.surface)) {
                ReaderTopBar(state, onAction, onBack, onOpenSurahList)
                ModeToggle(
                    mode = state.mode,
                    onModeChange = { onAction(ReaderAction.SetMode(it)) },
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                )
            }
        },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            when (state.mode) {
                QuranReaderMode.PerAyah -> PerAyahContent(state, onAction)
                QuranReaderMode.Page -> PageContent(state, onAction, pageAyahs)
            }
            state.audio?.let { audio ->
                AudioBar(
                    audio = audio,
                    onAction = onAction,
                    modifier = Modifier.align(Alignment.BottomCenter).padding(horizontal = 16.dp, vertical = 12.dp),
                )
            }
        }
    }
    ReaderSheets(state, onAction)
}

@Composable
private fun ReaderTopBar(
    state: ReaderUiState,
    onAction: (ReaderAction) -> Unit,
    onBack: () -> Unit,
    onOpenSurahList: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().statusBarsPadding().padding(start = 4.dp, end = 8.dp, top = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onBack) {
            Icon(DeinoIcons.ArrowLeft, contentDescription = "Kembali")
        }
        Column(Modifier.weight(1f)) {
            Text(
                text = state.surah?.nameLatin.orEmpty(),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = state.subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        TextButton(onClick = { onAction(ReaderAction.OpenFontSize) }) {
            Text(
                "Aa",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
        IconButton(onClick = onOpenSurahList) {
            Icon(DeinoIcons.List, contentDescription = "Daftar surah")
        }
    }
}

@Composable
private fun ModeToggle(mode: QuranReaderMode, onModeChange: (QuranReaderMode) -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        listOf(QuranReaderMode.Page to "Halaman", QuranReaderMode.PerAyah to "Per ayat").forEach { (value, label) ->
            val selected = value == mode
            Surface(
                modifier = Modifier.weight(1f).clip(CircleShape).clickable { onModeChange(value) },
                shape = CircleShape,
                color = if (selected) MaterialTheme.colorScheme.surfaceContainerLowest else MaterialTheme.colorScheme.surfaceContainerHigh,
                shadowElevation = if (selected) 1.dp else 0.dp,
            ) {
                Text(
                    text = label,
                    modifier = Modifier.padding(vertical = 8.dp),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                )
            }
        }
    }
}

/** Kotak kecil nomor ayat. Ayat terakhir dibaca diberi warna emas. */
@Composable
internal fun AyahNumberBadge(number: Int, highlighted: Boolean, modifier: Modifier = Modifier) {
    val container = if (highlighted) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.primaryContainer
    val content = if (highlighted) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onPrimaryContainer
    Box(
        modifier = modifier
            .size(32.dp)
            .clip(MaterialTheme.shapes.small)
            .background(container),
        contentAlignment = Alignment.Center,
    ) {
        Text(number.toString(), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = content)
    }
}
