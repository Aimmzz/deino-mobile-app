package com.deino.feature.quran.download

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.deino.core.designsystem.component.DeinoButton
import com.deino.core.designsystem.component.DeinoButtonStyle
import com.deino.core.designsystem.component.DeinoProgressBar
import com.deino.core.designsystem.component.MascotPose
import com.deino.core.designsystem.component.MascotStage
import com.deino.core.designsystem.icon.DeinoIcons
import com.deino.core.designsystem.theme.DeinoTheme
import com.deino.core.quran.domain.QuranDownloadProgress
import com.deino.core.quran.domain.QuranDownloadState
import com.deino.core.quran.domain.QuranTotals
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun QuranDownloadRoute(
    onFinished: () -> Unit,
    viewModel: QuranDownloadViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                QuranDownloadEffect.Finish -> onFinished()
            }
        }
    }
    QuranDownloadScreen(state = state, onAction = viewModel::onAction)
}

@Composable
fun QuranDownloadScreen(state: QuranDownloadUiState, onAction: (QuranDownloadAction) -> Unit) {
    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surface) {
        Column(
            modifier = Modifier
                .safeDrawingPadding()
                .padding(start = 24.dp, end = 24.dp, top = 24.dp, bottom = 28.dp),
        ) {
            when (val download = state.download) {
                null -> Spacer(Modifier.weight(1f))
                is QuranDownloadState.Downloading -> DownloadingContent(download.progress, onAction)
                is QuranDownloadState.RateLimited -> RateLimitedContent(download.progress, state.secondsUntilResume, onAction)
                is QuranDownloadState.Offline -> InterruptedContent(download.progress, offline = true, onAction)
                is QuranDownloadState.Failed -> InterruptedContent(download.progress, offline = false, onAction)
                is QuranDownloadState.Completed -> CompletedContent(download.progress, onAction)
            }
        }
    }
}

@Composable
private fun ColumnScope.DownloadingContent(progress: QuranDownloadProgress, onAction: (QuranDownloadAction) -> Unit) {
    ScrollableBody {
        Pill(
            text = "Satu langkah lagi",
            container = MaterialTheme.colorScheme.secondaryContainer,
            content = MaterialTheme.colorScheme.onSecondaryContainer,
        )
        MascotStage(MascotPose.Normal, MaterialTheme.colorScheme.primaryContainer)
        Headline("Menyiapkan Al-Qur'an untukmu")
        Body("Cukup sekali. Setelah ini kamu bisa membaca kapan saja, bahkan tanpa internet.")
        ProgressSection(
            label = progress.currentSurahLabel(),
            percent = progress.percent,
            fraction = progress.fraction,
            color = MaterialTheme.colorScheme.primary,
        )
        DetailCard {
            DetailRow(
                icon = DeinoIcons.Quran,
                iconTint = MaterialTheme.colorScheme.primary,
                title = "Arab dan terjemah",
                value = "${progress.savedAyahs.formatThousands()} dari ${QuranTotals.AYAHS.formatThousands()} ayat",
            )
            DetailRow(
                icon = DeinoIcons.Info,
                iconTint = MaterialTheme.colorScheme.onSurfaceVariant,
                title = "Tafsir dan audio",
                value = "Tidak diunduh, butuh internet",
            )
        }
    }
    DeinoButton(
        text = "Lanjut di latar belakang",
        onClick = { onAction(QuranDownloadAction.ContinueInBackground) },
        style = DeinoButtonStyle.Outline,
        modifier = Modifier.fillMaxWidth(),
    )
    Spacer(Modifier.height(14.dp))
    Text(
        text = "Kamu bisa mulai pakai Deino, unduhan tetap berjalan.",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun ColumnScope.RateLimitedContent(
    progress: QuranDownloadProgress,
    secondsLeft: Int,
    onAction: (QuranDownloadAction) -> Unit,
) {
    ScrollableBody {
        MascotStage(MascotPose.Sleep, MaterialTheme.colorScheme.tertiaryContainer)
        Headline("Server lagi istirahat sebentar")
        Body("Terlalu banyak yang mengunduh. Deino akan lanjut otomatis, progresmu aman.")
        ProgressSection(
            label = "Jeda di surah ${progress.currentSurahNumber ?: progress.downloadedSurahs + 1}",
            percent = progress.percent,
            fraction = progress.fraction,
            color = MaterialTheme.colorScheme.tertiary,
        )
        Pill(
            text = if (secondsLeft > 0) "Lanjut otomatis dalam $secondsLeft detik" else "Melanjutkan...",
            container = MaterialTheme.colorScheme.surfaceContainer,
            content = MaterialTheme.colorScheme.onSurface,
            icon = DeinoIcons.Clock,
            iconTint = MaterialTheme.colorScheme.tertiary,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        )
    }
    DeinoButton(
        text = "Lanjut di latar belakang",
        onClick = { onAction(QuranDownloadAction.ContinueInBackground) },
        style = DeinoButtonStyle.Outline,
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun ColumnScope.InterruptedContent(
    progress: QuranDownloadProgress,
    offline: Boolean,
    onAction: (QuranDownloadAction) -> Unit,
) {
    ScrollableBody {
        MascotStage(MascotPose.Sad, MaterialTheme.colorScheme.errorContainer)
        Headline(if (offline) "Koneksi internet terputus" else "Unduhan terhenti sebentar")
        Body(
            "${progress.downloadedSurahs} dari ${QuranTotals.SURAHS} surah sudah tersimpan dan bisa dibaca. " +
                if (offline) "Sisanya dilanjutkan saat kamu online lagi." else "Deino akan mencoba lagi otomatis.",
        )
        ProgressSection(
            label = "Tersimpan",
            percent = progress.percent,
            fraction = progress.fraction,
            color = MaterialTheme.colorScheme.outline,
            percentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        DetailCard {
            DetailRow(
                icon = if (offline) DeinoIcons.Cloud else DeinoIcons.Info,
                iconTint = MaterialTheme.colorScheme.onSurfaceVariant,
                title = if (offline) "Cek Wi-Fi atau data seluler" else "Server myQuran sedang bermasalah",
            )
            DetailRow(
                icon = DeinoIcons.Check,
                iconTint = MaterialTheme.colorScheme.primary,
                title = if (offline) "Unduhan lanjut sendiri saat online" else "Progresmu tetap aman",
            )
        }
    }
    DeinoButton(
        text = "Coba lagi",
        onClick = { onAction(QuranDownloadAction.Retry) },
        modifier = Modifier.fillMaxWidth(),
    )
    Spacer(Modifier.height(14.dp))
    DeinoButton(
        text = "Pakai yang sudah ada dulu",
        onClick = { onAction(QuranDownloadAction.UseExistingData) },
        style = DeinoButtonStyle.Outline,
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun ColumnScope.CompletedContent(progress: QuranDownloadProgress, onAction: (QuranDownloadAction) -> Unit) {
    ScrollableBody(centered = true) {
        MascotStage(MascotPose.Celebrate, MaterialTheme.colorScheme.primaryContainer, mascotSize = 190.dp)
        Headline("Al-Qur'an siap dibaca!")
        Body(
            "${QuranTotals.SURAHS} surah, ${progress.savedAyahs.formatThousands()} ayat, beserta terjemahnya " +
                "sudah tersimpan. Kamu bisa membaca tanpa internet.",
        )
        Pill(
            text = "${progress.storedBytes.formatMegabytes()} tersimpan offline",
            container = MaterialTheme.colorScheme.primaryContainer,
            content = MaterialTheme.colorScheme.onPrimaryContainer,
            icon = DeinoIcons.Check,
            iconTint = MaterialTheme.colorScheme.onPrimaryContainer,
        )
    }
    DeinoButton(
        text = "Mulai pakai Deino",
        onClick = { onAction(QuranDownloadAction.StartUsingApp) },
        modifier = Modifier.fillMaxWidth(),
    )
}

/** Isi atas yang bisa digulir di layar kecil; tombol tetap menempel di bawah. */
@Composable
private fun ColumnScope.ScrollableBody(centered: Boolean = false, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .weight(1f)
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = if (centered) {
            Arrangement.spacedBy(14.dp, Alignment.CenterVertically)
        } else {
            Arrangement.spacedBy(14.dp)
        },
        content = content,
    )
}

@Composable
private fun Headline(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.headlineSmall,
        color = MaterialTheme.colorScheme.onSurface,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun Body(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun ProgressSection(
    label: String,
    percent: Int,
    fraction: Float,
    color: Color,
    percentColor: Color = color,
) {
    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
            )
            Text(text = "$percent%", style = MaterialTheme.typography.labelLarge, color = percentColor)
        }
        DeinoProgressBar(progress = fraction, color = color)
    }
}

@Composable
private fun DetailCard(content: @Composable ColumnScope.() -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            content = content,
        )
    }
}

@Composable
private fun DetailRow(icon: ImageVector, iconTint: Color, title: String, value: String? = null) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(20.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
        if (value != null) {
            Text(
                text = value,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.End,
            )
        }
    }
}

@Composable
private fun Pill(
    text: String,
    container: Color,
    content: Color,
    icon: ImageVector? = null,
    iconTint: Color = content,
    border: BorderStroke? = null,
) {
    Surface(shape = CircleShape, color = container, border = border) {
        Row(
            modifier = Modifier.padding(start = if (icon != null) 14.dp else 12.dp, end = if (icon != null) 16.dp else 12.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (icon != null) Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(18.dp))
            Text(text = text, style = MaterialTheme.typography.labelLarge, color = content)
        }
    }
}

private fun QuranDownloadProgress.currentSurahLabel(): String {
    val number = currentSurahNumber ?: return "Menyiapkan daftar surah"
    val name = currentSurahName?.let { ", $it" }.orEmpty()
    return "Surah $number dari $totalSurahs$name"
}

