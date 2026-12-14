package com.deino.core.platform.audio

import kotlinx.coroutines.flow.StateFlow

/** Keadaan pemutar audio streaming. [url] menandai audio mana yang sedang dimainkan. */
sealed interface AudioPlaybackState {
    data object Idle : AudioPlaybackState
    data class Loading(val url: String) : AudioPlaybackState
    data class Playing(val url: String, val positionMs: Long, val durationMs: Long) : AudioPlaybackState
    data class Paused(val url: String, val positionMs: Long, val durationMs: Long) : AudioPlaybackState
    data class Completed(val url: String) : AudioPlaybackState
    data class Error(val url: String) : AudioPlaybackState
}

/**
 * Pemutar audio dari internet (tanpa cache ke disk). Satu instance per layar:
 * panggil [release] saat layar ditutup.
 */
interface AudioPlayer {
    val state: StateFlow<AudioPlaybackState>

    fun play(url: String)

    fun pause()

    fun resume()

    fun stop()

    fun release()
}
