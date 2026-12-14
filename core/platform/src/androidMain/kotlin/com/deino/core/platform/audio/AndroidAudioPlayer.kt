package com.deino.core.platform.audio

import android.media.AudioAttributes
import android.media.MediaPlayer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/** Streaming lewat MediaPlayer. Semua pemanggilan dari main thread. */
internal class AndroidAudioPlayer : AudioPlayer {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val _state = MutableStateFlow<AudioPlaybackState>(AudioPlaybackState.Idle)
    override val state: StateFlow<AudioPlaybackState> = _state.asStateFlow()

    private var player: MediaPlayer? = null
    private var progressJob: Job? = null

    override fun play(url: String) {
        releasePlayer()
        _state.value = AudioPlaybackState.Loading(url)
        val mediaPlayer = MediaPlayer()
        player = mediaPlayer
        mediaPlayer.setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                .build(),
        )
        mediaPlayer.setOnPreparedListener {
            it.start()
            startProgress(url)
        }
        mediaPlayer.setOnCompletionListener {
            progressJob?.cancel()
            _state.value = AudioPlaybackState.Completed(url)
        }
        mediaPlayer.setOnErrorListener { _, _, _ ->
            progressJob?.cancel()
            _state.value = AudioPlaybackState.Error(url)
            true
        }
        runCatching {
            mediaPlayer.setDataSource(url)
            mediaPlayer.prepareAsync()
        }.onFailure { _state.value = AudioPlaybackState.Error(url) }
    }

    override fun pause() {
        val current = _state.value as? AudioPlaybackState.Playing ?: return
        player?.pause()
        progressJob?.cancel()
        _state.value = AudioPlaybackState.Paused(current.url, current.positionMs, current.durationMs)
    }

    override fun resume() {
        val current = _state.value as? AudioPlaybackState.Paused ?: return
        player?.start()
        startProgress(current.url)
    }

    override fun stop() {
        releasePlayer()
        _state.value = AudioPlaybackState.Idle
    }

    override fun release() {
        stop()
        scope.cancel()
    }

    private fun startProgress(url: String) {
        progressJob?.cancel()
        progressJob = scope.launch {
            while (isActive) {
                val p = player ?: break
                _state.value = AudioPlaybackState.Playing(
                    url = url,
                    positionMs = p.currentPosition.toLong(),
                    durationMs = p.duration.toLong().coerceAtLeast(0),
                )
                delay(PROGRESS_INTERVAL_MS)
            }
        }
    }

    private fun releasePlayer() {
        progressJob?.cancel()
        player?.run {
            setOnPreparedListener(null)
            setOnCompletionListener(null)
            setOnErrorListener(null)
            runCatching { reset() }
            release()
        }
        player = null
    }

    private companion object {
        const val PROGRESS_INTERVAL_MS = 200L
    }
}
