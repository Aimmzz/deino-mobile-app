package com.deino.feature.home.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.deino.core.designsystem.component.DeinoProgressBar
import com.deino.core.designsystem.icon.DeinoIcons
import com.deino.core.quran.domain.QuranDownloadState

/** Figma "Beranda · Unduh di latar": progres unduhan Al-Qur'an, ketuk untuk membuka layar unduh. */
@Composable
fun QuranDownloadBanner(state: QuranDownloadState, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val title = when (state) {
        is QuranDownloadState.Downloading -> "Mengunduh Al-Qur'an"
        is QuranDownloadState.RateLimited -> "Unduhan dijeda sebentar"
        is QuranDownloadState.Offline -> "Unduhan menunggu internet"
        is QuranDownloadState.Failed -> "Unduhan terhenti"
        is QuranDownloadState.Completed -> "Al-Qur'an siap dibaca"
    }
    val accent = when (state) {
        is QuranDownloadState.RateLimited -> MaterialTheme.colorScheme.tertiary
        is QuranDownloadState.Offline, is QuranDownloadState.Failed -> MaterialTheme.colorScheme.outline
        else -> MaterialTheme.colorScheme.primary
    }
    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(2.dp, MaterialTheme.colorScheme.primaryContainer),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    DeinoIcons.Quran,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(20.dp),
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = "${state.progress.percent}%",
                        style = MaterialTheme.typography.labelLarge,
                        color = accent,
                    )
                }
                DeinoProgressBar(progress = state.progress.fraction, color = accent, height = 6.dp)
            }
        }
    }
}
