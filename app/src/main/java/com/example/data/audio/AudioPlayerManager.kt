package com.example.data.audio

import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.PlaybackParams
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.File

private const val TAG = "AudioPlayerManager"

val PLAYBACK_SPEED_OPTIONS = listOf(0.75f, 1.0f, 1.25f, 1.5f)

data class PlaybackState(
    val activeKey: String? = null,
    val isPlaying: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val speed: Float = 1.0f,
    val isLooping: Boolean = false,
) {
    val progress: Float
        get() = if (durationMs > 0L) (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f) else 0f
}

class AudioPlayerManager {
    private var mediaPlayer: MediaPlayer? = null
    private var progressJob: Job? = null
    private val scope = CoroutineScope(Dispatchers.Main.immediate)

    private val _state = MutableStateFlow(PlaybackState())
    val state: StateFlow<PlaybackState> = _state.asStateFlow()

    var onTrackCompleted: ((String) -> Unit)? = null

    fun togglePlay(key: String, filePath: String, onError: ((String) -> Unit)? = null) {
        val current = _state.value
        if (current.activeKey == key && mediaPlayer != null) {
            if (current.isPlaying) {
                runCatching { mediaPlayer?.pause() }
                progressJob?.cancel()
                _state.value = current.copy(isPlaying = false)
            } else {
                runCatching {
                    applySpeed(mediaPlayer, current.speed)
                    mediaPlayer?.start()
                    _state.value = current.copy(isPlaying = true)
                    startProgressLoop(key)
                }.onFailure { e ->
                    Log.e(TAG, "Failed to resume audio", e)
                    onError?.invoke("অডিও চালানো যায়নি।")
                }
            }
            return
        }

        val file = File(filePath)
        if (!file.exists()) {
            onError?.invoke("অডিও ফাইলটি খুঁজে পাওয়া যায়নি।")
            return
        }

        val preservedSpeed = current.speed
        val preservedLoop = current.isLooping
        stop(resetSpeed = false)
        try {
            val player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .build()
                )
                setDataSource(file.absolutePath)
                isLooping = preservedLoop
                setOnCompletionListener {
                    if (!_state.value.isLooping) {
                        progressJob?.cancel()
                        val finishedKey = _state.value.activeKey
                        _state.value = _state.value.copy(
                            isPlaying = false,
                            positionMs = _state.value.durationMs,
                        )
                        if (finishedKey != null) {
                            onTrackCompleted?.invoke(finishedKey)
                        }
                    }
                }
                setOnErrorListener { _, what, extra ->
                    Log.e(TAG, "MediaPlayer error what=$what extra=$extra")
                    stop(resetSpeed = false)
                    onError?.invoke("অডিও ফাইলটি প্লে করা যায়নি।")
                    true
                }
                prepare()
                applySpeed(this, preservedSpeed)
                start()
            }
            mediaPlayer = player
            _state.value = PlaybackState(
                activeKey = key,
                isPlaying = true,
                positionMs = 0L,
                durationMs = player.duration.toLong().coerceAtLeast(1L),
                speed = preservedSpeed,
                isLooping = preservedLoop,
            )
            startProgressLoop(key)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to play file $filePath", e)
            stop(resetSpeed = false)
            onError?.invoke("অডিও চালানো যায়নি: ${e.localizedMessage ?: "ফরম্যাট সমস্যা"}")
        }
    }

    fun cycleSpeed(): Float {
        val currentSpeed = _state.value.speed
        val idx = PLAYBACK_SPEED_OPTIONS.indexOfFirst { kotlin.math.abs(it - currentSpeed) < 0.05f }
        val nextSpeed = PLAYBACK_SPEED_OPTIONS[(idx + 1) % PLAYBACK_SPEED_OPTIONS.size]
        setSpeed(nextSpeed)
        return nextSpeed
    }

    fun setSpeed(speed: Float) {
        val clamped = speed.coerceIn(0.75f, 1.5f)
        _state.value = _state.value.copy(speed = clamped)
        val player = mediaPlayer ?: return
        if (_state.value.isPlaying) {
            applySpeed(player, clamped)
        }
    }

    private fun applySpeed(player: MediaPlayer?, speed: Float) {
        if (player == null) return
        runCatching {
            val params = PlaybackParams().apply { this.speed = speed }
            player.playbackParams = params
        }.onFailure { e ->
            Log.w(TAG, "Could not set playback speed $speed", e)
        }
    }

    fun toggleLoop(): Boolean {
        val next = !_state.value.isLooping
        _state.value = _state.value.copy(isLooping = next)
        runCatching { mediaPlayer?.isLooping = next }
        return next
    }

    fun skipByMs(key: String, deltaMs: Long) {
        val current = _state.value
        if (current.activeKey != key) return
        val player = mediaPlayer ?: return
        val targetMs = (current.positionMs + deltaMs).coerceIn(0L, current.durationMs)
        runCatching {
            player.seekTo(targetMs.toInt())
            _state.value = current.copy(positionMs = targetMs)
        }
    }

    fun seekToFraction(key: String, fraction: Float) {
        val current = _state.value
        if (current.activeKey != key) return
        val player = mediaPlayer ?: return
        val targetMs = (current.durationMs * fraction.coerceIn(0f, 1f)).toInt()
        runCatching {
            player.seekTo(targetMs)
            _state.value = current.copy(positionMs = targetMs.toLong())
        }
    }

    private fun startProgressLoop(key: String) {
        progressJob?.cancel()
        progressJob = scope.launch {
            while (isActive) {
                val player = mediaPlayer ?: break
                val playing = runCatching { player.isPlaying }.getOrDefault(false)
                val pos = runCatching { player.currentPosition.toLong() }.getOrDefault(0L)
                val dur = runCatching { player.duration.toLong() }.getOrDefault(_state.value.durationMs)
                if (_state.value.activeKey == key) {
                    _state.value = _state.value.copy(
                        isPlaying = playing,
                        positionMs = pos.coerceAtLeast(0L),
                        durationMs = dur.coerceAtLeast(1L),
                    )
                }
                if (!playing) break
                delay(60L)
            }
        }
    }

    fun stop(resetSpeed: Boolean = false) {
        progressJob?.cancel()
        progressJob = null
        val keptSpeed = if (resetSpeed) 1.0f else _state.value.speed
        val keptLoop = if (resetSpeed) false else _state.value.isLooping
        runCatching { mediaPlayer?.stop() }
        runCatching { mediaPlayer?.release() }
        mediaPlayer = null
        _state.value = PlaybackState(speed = keptSpeed, isLooping = keptLoop)
    }

    fun release() {
        stop(resetSpeed = true)
    }
}
