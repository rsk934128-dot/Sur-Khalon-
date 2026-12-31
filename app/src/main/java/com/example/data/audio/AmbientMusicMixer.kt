package com.example.data.audio

import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

data class BackgroundMusicTrack(
    val id: String,
    val labelBn: String,
    val labelEn: String,
)

val BACKGROUND_MUSIC_TRACKS = listOf(
    BackgroundMusicTrack("none", "বন্ধ", "Off"),
    BackgroundMusicTrack("warm_pad", "ওয়ার্ম প্যাড", "Warm Pad"),
    BackgroundMusicTrack("calm_lofi", "শান্ত লো-ফাই", "Calm Lo-Fi"),
    BackgroundMusicTrack("news_pulse", "সংবাদ বিট", "News Pulse"),
)

object AmbientMusicMixer {
    private const val TWO_PI = 2.0 * PI

    /**
     * Generates a clean 6-second WAV preview clip of a procedural background music track.
     */
    fun generatePreviewWav(trackId: String, durationSec: Int = 6, sampleRate: Int = 24000): ByteArray {
        val totalSamples = durationSec * sampleRate
        val pcm = ByteArray(totalSamples * 2)
        val fadeSamples = max(1, (sampleRate * 0.4).toInt())

        for (i in 0 until totalSamples) {
            val t = i.toDouble() / sampleRate.toDouble()
            val fadeIn = min(1.0, i.toDouble() / fadeSamples)
            val fadeOut = min(1.0, (totalSamples - 1 - i).toDouble() / fadeSamples)
            val env = (fadeIn * fadeOut).coerceIn(0.0, 1.0)
            val value = (sampleTrack(trackId, t) * 14_500.0 * env)
                .toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
            pcm[i * 2] = (value and 0xFF).toByte()
            pcm[i * 2 + 1] = ((value shr 8) and 0xFF).toByte()
        }

        return WavAudioUtils.wrapPcmAsWav(pcm, sampleRate = sampleRate, channels = 1, bitsPerSample = 16)
    }

    /**
     * Mixes a procedurally generated royalty-free ambient music bed underneath
     * a 16-bit mono PCM WAV speech clip, returning a new valid WAV byte array.
     */
    fun mixIntoWav(
        wavBytes: ByteArray,
        trackId: String,
        volume: Float,
        smartDucking: Boolean = true,
    ): ByteArray {
        val clampedVol = volume.coerceIn(0f, 0.45f)
        if (trackId == "none" || clampedVol <= 0.01f || wavBytes.size <= 44) {
            return wavBytes
        }

        val header = ByteBuffer.wrap(wavBytes, 0, 44).order(ByteOrder.LITTLE_ENDIAN)
        val isRiff = wavBytes[0] == 'R'.code.toByte() &&
            wavBytes[1] == 'I'.code.toByte() &&
            wavBytes[2] == 'F'.code.toByte() &&
            wavBytes[3] == 'F'.code.toByte()
        if (!isRiff) return wavBytes

        val channels = header.getShort(22).toInt().coerceAtLeast(1)
        val sampleRate = header.getInt(24).takeIf { it in 8000..96000 } ?: 24000
        val bitsPerSample = header.getShort(34).toInt()
        if (bitsPerSample != 16) return wavBytes

        val pcmOffset = 44
        val pcmBytesLen = wavBytes.size - pcmOffset
        val totalSamples = pcmBytesLen / 2
        val outBytes = wavBytes.copyOf()

        val fadeInSamples = max(1, (sampleRate * channels * 0.45).toInt())
        val fadeOutSamples = max(1, (sampleRate * channels * 0.85).toInt())

        // Sidechain attack (~18ms fast dip on speech) & release (~420ms gentle swell in pauses)
        val attackCoeff = exp(-1.0 / max(1.0, sampleRate * channels * 0.018))
        val releaseCoeff = exp(-1.0 / max(1.0, sampleRate * channels * 0.42))
        var speechEnv = 0.0

        for (i in 0 until totalSamples) {
            val byteIdx = pcmOffset + i * 2
            val low = wavBytes[byteIdx].toInt() and 0xFF
            val high = wavBytes[byteIdx + 1].toInt()
            val speechSample = (high shl 8) or low

            val timeSec = (i / channels).toDouble() / sampleRate.toDouble()
            val rawMusic = sampleTrack(trackId, timeSec)

            val fadeIn = min(1.0, i.toDouble() / fadeInSamples)
            val fadeOut = min(1.0, (totalSamples - 1 - i).toDouble() / fadeOutSamples)
            val envelope = (fadeIn * fadeOut).coerceIn(0.0, 1.0)

            val duckFactor = if (smartDucking) {
                val rect = (abs(speechSample) / 32768.0).coerceIn(0.0, 1.0)
                val target = if (rect > 0.035) (rect * 3.8).coerceIn(0.0, 1.0) else 0.0
                val coeff = if (target > speechEnv) attackCoeff else releaseCoeff
                speechEnv = coeff * speechEnv + (1.0 - coeff) * target
                // Duck down to ~34% during active speech, swell to 100% during pauses
                (1.0 - speechEnv * 0.66).coerceIn(0.34, 1.0)
            } else {
                1.0
            }
            val musicSample = rawMusic * 14_000.0 * clampedVol * envelope * duckFactor

            val mixed = (speechSample + musicSample).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
            outBytes[byteIdx] = (mixed and 0xFF).toByte()
            outBytes[byteIdx + 1] = ((mixed shr 8) and 0xFF).toByte()
        }

        return outBytes
    }

    private fun sampleTrack(trackId: String, t: Double): Double {
        return when (trackId) {
            "warm_pad" -> {
                val chordIndex = ((t / 4.0).toInt()) % 4
                val roots = when (chordIndex) {
                    0 -> doubleArrayOf(130.81, 196.00, 246.94, 329.63)
                    1 -> doubleArrayOf(110.00, 164.81, 220.00, 261.63)
                    2 -> doubleArrayOf(146.83, 220.00, 261.63, 349.23)
                    else -> doubleArrayOf(123.47, 196.00, 246.94, 293.66)
                }
                val lfo = 0.72 + 0.28 * sin(TWO_PI * 0.18 * t)
                val barPhase = (t % 4.0) / 4.0
                val swell = sin(PI * barPhase).coerceIn(0.25, 1.0)
                var sum = 0.0
                for (freq in roots) {
                    sum += sin(TWO_PI * freq * t) * 0.20 + sin(TWO_PI * (freq * 1.003) * t) * 0.12
                }
                (sum / roots.size) * lfo * swell * 1.8
            }

            "calm_lofi" -> {
                val beat = t % 2.4
                val pluckEnv = exp(-beat * 2.1)
                val step = ((t / 2.4).toInt()) % 4
                val freqs = when (step) {
                    0 -> doubleArrayOf(174.61, 261.63, 329.63)
                    1 -> doubleArrayOf(164.81, 246.94, 293.66)
                    2 -> doubleArrayOf(146.83, 220.00, 261.63)
                    else -> doubleArrayOf(130.81, 196.00, 246.94)
                }
                val keys = (sin(TWO_PI * freqs[0] * t) + 0.7 * sin(TWO_PI * freqs[1] * t) + 0.55 * sin(TWO_PI * freqs[2] * t)) / 2.25
                val sub = sin(TWO_PI * (freqs[0] * 0.5) * t) * 0.35
                (keys * pluckEnv * 0.85 + sub * 0.45)
            }

            "news_pulse" -> {
                val pulsePhase = t % 0.5
                val pulseEnv = exp(-pulsePhase * 12.0)
                val drone = sin(TWO_PI * 98.0 * t) * 0.32 + sin(TWO_PI * 146.83 * t) * 0.22
                val shimmer = sin(TWO_PI * 293.66 * t) * (0.25 + 0.15 * sin(TWO_PI * 0.5 * t)) * 0.25
                val tick = sin(TWO_PI * 196.0 * t) * pulseEnv * 0.22
                drone + shimmer + tick
            }

            else -> 0.0
        }
    }
}
