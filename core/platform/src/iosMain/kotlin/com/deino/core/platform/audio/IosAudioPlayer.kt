package com.deino.core.platform.audio

import kotlinx.cinterop.ExperimentalForeignApi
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
import platform.AVFAudio.AVAudioSession
import platform.AVFAudio.AVAudioSessionCategoryPlayback
import platform.AVFoundation.AVPlayer
import platform.AVFoundation.AVPlayerItem
import platform.AVFoundation.AVPlayerItemDidPlayToEndTimeNotification
import platform.AVFoundation.AVPlayerItemStatusFailed
import platform.AVFoundation.AVPlayerItemStatusReadyToPlay
import platform.AVFoundation.currentItem
import platform.AVFoundation.currentTime
import platform.AVFoundation.duration
import platform.AVFoundation.pause
import platform.AVFoundation.play
import platform.CoreMedia.CMTimeGetSeconds
import platform.Foundation.NSNotificationCenter
import platform.Foundation.NSOperationQueue
import platform.Foundation.NSURL
import platform.darwin.NSObjectProtocol

/** Streaming lewat AVPlayer. Status dibaca berkala karena KVO repot dipakai dari Kotlin. */
@OptIn(ExperimentalForeignApi::class)
internal class IosAudioPlayer : AudioPlayer {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private val _state = MutableStateFlow<AudioPlaybackState>(AudioPlaybackState.Idle)
    override val state: StateFlow<AudioPlaybackState> = _state.asStateFlow()

    private var player: AVPlayer? = null
    private var endObserver: NSObjectProtocol? = null
    private var pollJob: Job? = null

    override fun play(url: String) {
        releasePlayer()
        val nsUrl = NSURL.URLWithString(url)
        if (nsUrl == null) {
            _state.value = AudioPlaybackState.Error(url)
            return
        }
        runCatching { AVAudioSession.sharedInstance().setCategory(AVAudioSessionCategoryPlayback, null) }
        _state.value = AudioPlaybackState.Loading(url)
        val item = AVPlayerItem(uRL = nsUrl)
        val avPlayer = AVPlayer(playerItem = item)
        player = avPlayer
        endObserver = NSNotificationCenter.defaultCenter.addObserverForName(
            name = AVPlayerItemDidPlayToEndTimeNotification,
            `object` = item,
            queue = NSOperationQueue.mainQueue,
        ) { _ ->
            pollJob?.cancel()
            _state.value = AudioPlaybackState.Completed(url)
        }
        avPlayer.play()
        startPolling(url)
    }

    override fun pause() {
        val current = _state.value as? AudioPlaybackState.Playing ?: return
        player?.pause()
        pollJob?.cancel()
        _state.value = AudioPlaybackState.Paused(current.url, current.positionMs, current.durationMs)
    }

    override fun resume() {
        val current = _state.value as? AudioPlaybackState.Paused ?: return
        player?.play()
        startPolling(current.url)
    }

    override fun stop() {
        releasePlayer()
        _state.value = AudioPlaybackState.Idle
    }

    override fun release() {
        stop()
        scope.cancel()
    }

    private fun startPolling(url: String) {
        pollJob?.cancel()
        pollJob = scope.launch {
            while (isActive) {
                val item = player?.currentItem ?: break
                when (item.status) {
                    AVPlayerItemStatusFailed -> {
                        _state.value = AudioPlaybackState.Error(url)
                        break
                    }
                    AVPlayerItemStatusReadyToPlay -> {
                        val position = CMTimeGetSeconds(item.currentTime())
                        val duration = CMTimeGetSeconds(item.duration)
                        _state.value = AudioPlaybackState.Playing(
                            url = url,
                            positionMs = (position * 1000).toLongOrZero(),
                            durationMs = (duration * 1000).toLongOrZero(),
                        )
                    }
                    else -> Unit
                }
                delay(POLL_INTERVAL_MS)
            }
        }
    }

    private fun releasePlayer() {
        pollJob?.cancel()
        endObserver?.let { NSNotificationCenter.defaultCenter.removeObserver(it) }
        endObserver = null
        player?.pause()
        player = null
    }

    private fun Double.toLongOrZero(): Long = if (isNaN() || isInfinite()) 0L else toLong()

    private companion object {
        const val POLL_INTERVAL_MS = 250L
    }
}
