package com.deino.feature.quran.download

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.deino.core.datastore.AppSettingsRepository
import com.deino.core.quran.domain.QuranDownloadRepository
import com.deino.core.quran.domain.QuranDownloadState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.math.ceil
import kotlin.time.Duration.Companion.seconds

@OptIn(ExperimentalCoroutinesApi::class)
class QuranDownloadViewModel(
    private val repository: QuranDownloadRepository,
    private val settings: AppSettingsRepository,
) : ViewModel() {

    val state: StateFlow<QuranDownloadUiState> = repository.state
        .flatMapLatest { download ->
            if (download is QuranDownloadState.RateLimited) countdown(download) else flowOf(QuranDownloadUiState(download))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), QuranDownloadUiState())

    private val _effects = Channel<QuranDownloadEffect>(Channel.BUFFERED)
    val effects: Flow<QuranDownloadEffect> = _effects.receiveAsFlow()

    init {
        repository.start()
    }

    fun onAction(action: QuranDownloadAction) {
        when (action) {
            QuranDownloadAction.Retry -> repository.retryNow()
            QuranDownloadAction.ContinueInBackground,
            QuranDownloadAction.UseExistingData,
            QuranDownloadAction.StartUsingApp,
            -> finish()
        }
    }

    private fun finish() {
        viewModelScope.launch {
            settings.setQuranDownloadDismissed(true)
            _effects.send(QuranDownloadEffect.Finish)
        }
    }

    private fun countdown(download: QuranDownloadState.RateLimited) = flow {
        while (true) {
            val left = -download.resumeAt.elapsedNow()
            val seconds = ceil(left.inWholeMilliseconds / 1000.0).toInt().coerceAtLeast(0)
            emit(QuranDownloadUiState(download, seconds))
            if (seconds == 0) break
            delay(1.seconds)
        }
    }
}
