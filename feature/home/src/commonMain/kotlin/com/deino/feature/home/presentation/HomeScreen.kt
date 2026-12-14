package com.deino.feature.home.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.deino.core.designsystem.component.DeinoButton
import com.deino.core.designsystem.component.DeinoButtonStyle
import com.deino.core.designsystem.icon.DeinoIcons
import com.deino.core.designsystem.theme.DeinoTheme
import com.deino.core.quran.domain.QuranDownloadState
import com.deino.core.quran.domain.model.LastRead
import com.deino.core.quran.domain.model.QuranConstants
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun HomeRoute(
    onOpenQuranDownload: () -> Unit,
    onOpenQuran: () -> Unit,
    onContinueReading: (surah: Int, ayah: Int) -> Unit,
    onOpenDoa: () -> Unit,
    onOpenQibla: () -> Unit,
    onOpenFasting: () -> Unit,
    onOpenLearn: () -> Unit,
    viewModel: HomeViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    HomeScreen(state, onOpenQuranDownload, onOpenQuran, onContinueReading, onOpenDoa, onOpenQibla, onOpenFasting, onOpenLearn)
}

@Composable
fun HomeScreen(
    state: HomeUiState,
    onOpenQuranDownload: () -> Unit,
    onOpenQuran: () -> Unit,
    onContinueReading: (surah: Int, ayah: Int) -> Unit,
    onOpenDoa: () -> Unit,
    onOpenQibla: () -> Unit,
    onOpenFasting: () -> Unit,
    onOpenLearn: () -> Unit,
) {
    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surface) {
        Column(
            modifier = Modifier
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(DeinoTheme.spacing.xl),
            verticalArrangement = Arrangement.spacedBy(DeinoTheme.spacing.lg),
        ) {
            Text(state.greeting, style = MaterialTheme.typography.headlineLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(DeinoTheme.spacing.md)) {
                Shortcut(DeinoIcons.Doa, "Doa dan dzikir", onOpenDoa, Modifier.weight(1f))
                Shortcut(DeinoIcons.Compass, "Arah kiblat", onOpenQibla, Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(DeinoTheme.spacing.md)) {
                Shortcut(DeinoIcons.Bowl, "Puasa dan menu", onOpenFasting, Modifier.weight(1f))
                Shortcut(DeinoIcons.School, "Edukasi", onOpenLearn, Modifier.weight(1f))
            }
            val download = state.quranDownload
            if (download != null && download !is QuranDownloadState.Completed) {
                QuranDownloadBanner(state = download, onClick = onOpenQuranDownload)
            }
            Card(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = QuranConstants.BASMALAH,
                    style = DeinoTheme.textStyles.ayat,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(DeinoTheme.spacing.lg),
                )
            }
            state.lastRead?.let { lastRead ->
                ContinueReadingCard(lastRead, onClick = { onContinueReading(lastRead.surahNumber, lastRead.ayahNumber) })
            }
            DeinoButton(
                text = "Baca Al-Qur'an",
                onClick = onOpenQuran,
                style = if (state.lastRead == null) DeinoButtonStyle.Primary else DeinoButtonStyle.Outline,
                modifier = Modifier.fillMaxWidth(),
            )
            Text(
                "Fitur lain di Beranda menyusul satu per satu.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun Shortcut(icon: ImageVector, label: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        color = colors.surfaceContainerLowest,
        border = BorderStroke(1.dp, colors.outlineVariant),
    ) {
        Row(
            Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(Modifier.size(36.dp).background(colors.primaryContainer, MaterialTheme.shapes.medium), Alignment.Center) {
                Icon(icon, contentDescription = null, tint = colors.primary, modifier = Modifier.size(20.dp))
            }
            Text(label, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        }
    }
}

/** Figma Tilawah "Terakhir dibaca": nama surah, ayat, dan tombol Lanjut baca. */
@Composable
private fun ContinueReadingCard(lastRead: LastRead, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        "Terakhir dibaca",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        "${lastRead.surahName}, ayat ${lastRead.ayahNumber}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
            DeinoButton(text = "Lanjut baca", onClick = onClick, modifier = Modifier.fillMaxWidth())
        }
    }
}
