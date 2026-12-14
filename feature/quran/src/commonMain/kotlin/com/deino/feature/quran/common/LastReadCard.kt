package com.deino.feature.quran.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.deino.core.designsystem.icon.DeinoIcons
import com.deino.core.designsystem.theme.DeinoTheme
import com.deino.core.quran.domain.model.LastRead

/** Kartu hijau "Terakhir dibaca" dengan tombol lanjut. */
@Composable
internal fun LastReadCard(lastRead: LastRead, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Box(modifier.fillMaxWidth()) {
        // Bayangan bawah ala tombol 3D.
        Surface(
            modifier = Modifier.matchParentSize().padding(top = 4.dp),
            shape = MaterialTheme.shapes.extraLarge,
            color = DeinoTheme.colors.primaryShadow,
        ) {}
        Surface(
            onClick = onClick,
            modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp),
            shape = MaterialTheme.shapes.extraLarge,
            color = colors.primary,
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Column(Modifier.weight(1f)) {
                    Text("Terakhir dibaca", style = MaterialTheme.typography.labelSmall, color = colors.onPrimary)
                    Text(
                        "${lastRead.surahName}, ayat ${lastRead.ayahNumber}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = colors.onPrimary,
                    )
                    Text(
                        listOfNotNull(
                            lastRead.juz?.let { "Juz $it" },
                            lastRead.page?.let { "halaman $it" },
                            relativeDayTime(lastRead.savedAtEpochMillis),
                        ).joinToString(", "),
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onPrimary,
                    )
                }
                Surface(shape = CircleShape, color = colors.surfaceContainerLowest, modifier = Modifier.size(44.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(DeinoIcons.ArrowRight, contentDescription = "Lanjut baca", tint = colors.primary)
                    }
                }
            }
        }
    }
}
