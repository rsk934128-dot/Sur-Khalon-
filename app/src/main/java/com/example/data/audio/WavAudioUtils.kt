package com.example.data.audio

import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

object WavAudioUtils {
    private const val DEFAULT_SAMPLE_RATE = 24000
    private const val DEFAULT_CHANNELS = 1
    private const val DEFAULT_BITS_PER_SAMPLE = 16

    /**
     * Converts raw PCM bytes returned by Gemini TTS into a valid RIFF/WAV file
     * if they do not already contain a RIFF header.
     */
    fun ensureWavBytes(audioBytes: ByteArray, mimeType: String?): ByteArray {
        if (audioBytes.size >= 12 &&
            audioBytes[0] == 'R'.code.toByte() &&
            audioBytes[1] == 'I'.code.toByte() &&
            audioBytes[2] == 'F'.code.toByte() &&
            audioBytes[3] == 'F'.code.toByte()
        ) {
            return audioBytes
        }

        val sampleRate = parseSampleRate(mimeType) ?: DEFAULT_SAMPLE_RATE
        return wrapPcmAsWav(
            pcmData = audioBytes,
            sampleRate = sampleRate,
            channels = DEFAULT_CHANNELS,
            bitsPerSample = DEFAULT_BITS_PER_SAMPLE,
        )
    }

    private fun parseSampleRate(mimeType: String?): Int? {
        if (mimeType.isNullOrBlank()) return null
        val match = Regex("rate=(\\d+)", RegexOption.IGNORE_CASE).find(mimeType)
        return match?.groupValues?.getOrNull(1)?.toIntOrNull()?.takeIf { it in 8000..96000 }
    }

    fun wrapPcmAsWav(
        pcmData: ByteArray,
        sampleRate: Int = DEFAULT_SAMPLE_RATE,
        channels: Int = DEFAULT_CHANNELS,
        bitsPerSample: Int = DEFAULT_BITS_PER_SAMPLE,
    ): ByteArray {
        val byteRate = sampleRate * channels * bitsPerSample / 8
        val blockAlign = channels * bitsPerSample / 8
        val totalDataLen = pcmData.size + 36

        val header = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN).apply {
            put("RIFF".toByteArray(Charsets.US_ASCII))
            putInt(totalDataLen)
            put("WAVE".toByteArray(Charsets.US_ASCII))
            put("fmt ".toByteArray(Charsets.US_ASCII))
            putInt(16) // PCM chunk size
            putShort(1) // AudioFormat 1 = PCM
            putShort(channels.toShort())
            putInt(sampleRate)
            putInt(byteRate)
            putShort(blockAlign.toShort())
            putShort(bitsPerSample.toShort())
            put("data".toByteArray(Charsets.US_ASCII))
            putInt(pcmData.size)
        }.array()

        return header + pcmData
    }

    fun estimateWavDurationMs(wavBytes: ByteArray): Long {
        if (wavBytes.size <= 44) return 0L
        return runCatching {
            val buf = ByteBuffer.wrap(wavBytes, 0, 44).order(ByteOrder.LITTLE_ENDIAN)
            val byteRate = buf.getInt(28)
            if (byteRate <= 0) 0L else ((wavBytes.size - 44).toLong() * 1000L) / byteRate
        }.getOrDefault(0L)
    }

    /**
     * Generates normalized bar peaks (0.12f..1.0f) from 16-bit PCM WAV data for rendering waveform UI.
     */
    fun extractWaveformPeaks(wavBytes: ByteArray, barCount: Int = 36): List<Float> {
        val pcmStart = if (wavBytes.size > 44 && wavBytes[0] == 'R'.code.toByte()) 44 else 0
        val totalSamples = (wavBytes.size - pcmStart) / 2
        if (totalSamples <= barCount) {
            return List(barCount) { index ->
                val phase = (index % 7) / 7f
                (0.25f + phase * 0.5f).coerceIn(0.18f, 0.9f)
            }
        }

        val samplesPerBar = max(1, totalSamples / barCount)
        val rawPeaks = FloatArray(barCount)
        var maxPeak = 1f

        for (bar in 0 until barCount) {
            val startSample = bar * samplesPerBar
            val endSample = min(totalSamples, startSample + samplesPerBar)
            val step = max(1, (endSample - startSample) / 64)
            var peak = 0
            var s = startSample
            while (s < endSample) {
                val byteIdx = pcmStart + s * 2
                if (byteIdx + 1 < wavBytes.size) {
                    val low = wavBytes[byteIdx].toInt() and 0xFF
                    val high = wavBytes[byteIdx + 1].toInt()
                    val sample = (high shl 8) or low
                    val amp = abs(sample)
                    if (amp > peak) peak = amp
                }
                s += step
            }
            rawPeaks[bar] = peak.toFloat()
            if (peak > maxPeak) maxPeak = peak.toFloat()
        }

        return rawPeaks.map { value ->
            (value / maxPeak).coerceIn(0.12f, 1.0f)
        }
    }

    fun peaksToCsv(peaks: List<Float>): String =
        peaks.joinToString(",") { String.format(java.util.Locale.US, "%.2f", it) }

    fun csvToPeaks(csv: String, fallbackCount: Int = 36): List<Float> {
        if (csv.isBlank()) {
            return List(fallbackCount) { i -> 0.2f + ((i * 19) % 65) / 100f }
        }
        return csv.split(",").mapNotNull { it.toFloatOrNull() }.ifEmpty {
            List(fallbackCount) { i -> 0.2f + ((i * 19) % 65) / 100f }
        }
    }

    fun formatDurationMs(durationMs: Long): String {
        val totalSeconds = max(0L, durationMs / 1000L)
        val minutes = totalSeconds / 60L
        val seconds = totalSeconds % 60L
        return String.format(java.util.Locale.US, "%02d:%02d", minutes, seconds)
    }
}
