package com.deino.feature.home.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.deino.core.designsystem.component.DeinoButton
import com.deino.core.designsystem.component.DeinoButtonStyle
import com.deino.core.designsystem.theme.DeinoTheme
import com.deino.core.quran.domain.QuranDownloadState
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun HomeRoute(
    onOpenQuranDownload: () -> Unit,
    viewModel: HomeViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    HomeScreen(state = state, onAction = viewModel::onAction, onOpenQuranDownload = onOpenQuranDownload)
}

@Composable
fun HomeScreen(state: HomeUiState, onAction: (HomeAction) -> Unit, onOpenQuranDownload: () -> Unit) {
    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surface) {
        Column(
            modifier = Modifier
                .safeDrawingPadding()
                .padding(DeinoTheme.spacing.xl),
            verticalArrangement = Arrangement.spacedBy(DeinoTheme.spacing.lg),
        ) {
            Text(state.greeting, style = MaterialTheme.typography.headlineLarge)
            val download = state.quranDownload
            if (download != null && download !is QuranDownloadState.Completed) {
                QuranDownloadBanner(state = download, onClick = onOpenQuranDownload)
            }
            Text(
                "Kerangka aplikasi Deino siap. Fitur menyusul satu per satu.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Card(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيْمِ",
                    style = DeinoTheme.textStyles.ayat,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(DeinoTheme.spacing.lg),
                )
            }
            DeinoButton(
                text = "Mulai",
                onClick = { onAction(HomeAction.OnStartClick) },
                modifier = Modifier.fillMaxWidth(),
            )
            DeinoButton(
                text = "+${state.tapCount * 10} XP",
                onClick = { onAction(HomeAction.OnStartClick) },
                style = DeinoButtonStyle.Secondary,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
