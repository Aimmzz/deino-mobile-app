package com.deino.feature.doa.detail

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.deino.core.designsystem.component.DeinoButton
import com.deino.core.designsystem.component.DeinoButtonStyle
import com.deino.core.designsystem.icon.DeinoIcons
import com.deino.core.designsystem.theme.DeinoTheme
import com.deino.core.doa.domain.Doa
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun DoaDetailRoute(doaId: Int, onBack: () -> Unit) {
    val viewModel: DoaDetailViewModel = koinViewModel(key = "doa-$doaId", parameters = { parametersOf(doaId) })
    val doa by viewModel.doa.collectAsStateWithLifecycle()
    DoaDetailScreen(doa, onBack, viewModel::toggleFavorite, viewModel::share)
}

/** Figma "Doa detail": teks Arab, latin, arti, dan sumber. */
@Composable
internal fun DoaDetailScreen(doa: Doa?, onBack: () -> Unit, onToggleFavorite: () -> Unit, onShare: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
        Row(Modifier.padding(start = 4.dp, top = 8.dp, end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(DeinoIcons.ArrowLeft, contentDescription = "Kembali") }
            Text(
                doa?.name.orEmpty(),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            if (doa != null) {
                IconButton(onClick = onToggleFavorite) {
                    Icon(
                        if (doa.isFavorite) DeinoIcons.Star else DeinoIcons.StarOutline,
                        contentDescription = if (doa.isFavorite) "Hapus dari favorit" else "Jadikan favorit",
                        tint = if (doa.isFavorite) colors.secondary else colors.onSurfaceVariant,
                    )
                }
            }
        }
        if (doa == null) {
            Box(Modifier.fillMaxSize(), Alignment.Center) { CircularProgressIndicator() }
            return@Column
        }
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 24.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(doa.group, style = MaterialTheme.typography.labelLarge, color = colors.primary, fontWeight = FontWeight.Bold)
            Surface(
                shape = MaterialTheme.shapes.extraLarge,
                color = colors.surfaceContainerLowest,
                border = BorderStroke(1.dp, colors.outlineVariant),
            ) {
                Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text(
                        doa.arabic,
                        style = DeinoTheme.textStyles.ayat,
                        textAlign = TextAlign.Right,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Text(
                        doa.latin,
                        style = MaterialTheme.typography.bodyLarge,
                        fontStyle = FontStyle.Italic,
                        color = colors.primary,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
            Text("Artinya", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(doa.translation, style = MaterialTheme.typography.bodyLarge)
            if (doa.about.isNotBlank()) {
                Text("Sumber", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(doa.about, style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
            }
        }
        DeinoButton(
            text = "Bagikan doa",
            onClick = onShare,
            style = DeinoButtonStyle.Outline,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 12.dp),
        )
    }
}
