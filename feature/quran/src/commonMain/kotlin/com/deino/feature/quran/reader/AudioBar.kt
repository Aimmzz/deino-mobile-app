package com.deino.feature.quran.reader

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.deino.core.designsystem.component.DeinoProgressBar
import com.deino.core.designsystem.icon.DeinoIcons

/** Pemutar mini di bawah layar baca. Audio di-streaming, jadi gagal saat offline. */
@Composable
internal fun AudioBar(audio: AudioUi, onAction: (ReaderAction) -> Unit, modifier: Modifier = Modifier) {
    if (audio.status == AudioStatus.Error) {
        AudioErrorBar(onAction, modifier)
        return
    }
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        color = colors.inverseSurface,
        shadowElevation = 6.dp,
    ) {
        Column(Modifier.padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Surface(
                    onClick = { onAction(ReaderAction.TogglePlayPause) },
                    shape = CircleShape,
                    color = colors.primary,
                    modifier = Modifier.size(44.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        when (audio.status) {
                            AudioStatus.Loading -> CircularProgressIndicator(
                                color = colors.onPrimary,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(20.dp),
                            )
                            AudioStatus.Playing -> Icon(DeinoIcons.Pause, "Jeda", tint = colors.onPrimary, modifier = Modifier.size(20.dp))
                            else -> Icon(DeinoIcons.Play, "Putar", tint = colors.onPrimary, modifier = Modifier.size(20.dp))
                        }
                    }
                }
                Column(Modifier.weight(1f)) {
                    Text(
                        "${audio.surahName}, ayat ${audio.ayahNumber}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = colors.inverseOnSurface,
                    )
                    Text(
                        if (audio.status == AudioStatus.Loading) "Memuat audio…" else "Streaming, ayat berikutnya otomatis",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.inverseOnSurface.copy(alpha = 0.8f),
                    )
                }
                IconButton(onClick = { onAction(ReaderAction.StopAudio) }) {
                    Icon(DeinoIcons.Close, "Tutup pemutar", tint = colors.inverseOnSurface, modifier = Modifier.size(20.dp))
                }
            }
            Spacer(Modifier.height(10.dp))
            DeinoProgressBar(
                progress = audio.progress,
                height = 4.dp,
                trackColor = colors.inverseOnSurface.copy(alpha = 0.2f),
                modifier = Modifier.padding(end = 8.dp),
            )
        }
    }
}

@Composable
private fun AudioErrorBar(onAction: (ReaderAction) -> Unit, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        color = colors.surfaceContainerLowest,
        shadowElevation = 6.dp,
    ) {
        Row(
            modifier = Modifier.padding(start = 16.dp, end = 4.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier.size(44.dp).clip(CircleShape).background(colors.errorContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(DeinoIcons.Cloud, null, tint = colors.error, modifier = Modifier.size(20.dp))
            }
            Column(Modifier.weight(1f)) {
                Text("Audio tidak bisa diputar", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(
                    "Audio diputar langsung dari internet.",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant,
                )
            }
            TextButton(onClick = { onAction(ReaderAction.RetryAudio) }) {
                Text("Coba lagi", fontWeight = FontWeight.Bold)
            }
            IconButton(onClick = { onAction(ReaderAction.StopAudio) }) {
                Icon(DeinoIcons.Close, "Tutup", modifier = Modifier.size(20.dp))
            }
        }
    }
}
