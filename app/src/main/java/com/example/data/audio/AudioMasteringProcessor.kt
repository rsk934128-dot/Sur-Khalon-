package com.example.data.audio

import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.tanh

enum class MasteringPreset(
    val id: String,
    val labelBn: String,
    val labelEn: String,
) {
    CLEAN("clean", "ক্লিন", "Clean"),
    BROADCAST("broadcast", "ব্রডকাস্ট EQ", "Broadcast"),
    WARM_PODCAST("warm", "ওয়ার্ম পডকাস্ট", "Warm Pod"),
    HALL_REVERB("reverb", "স্টুডিও রিভার্ব", "Reverb");

    companion object {
        fun fromId(id: String): MasteringPreset =
            entries.firstOrNull { it.id == id } ?: CLEAN
    }
}

data class MasteringOptions(
    val preset: MasteringPreset = MasteringPreset.CLEAN,
    val autoTrimSilence: Boolean = false,
    val fadeInOut: Boolean = true,
    val smartDucking: Boolean = true,
)

object AudioMasteringProcessor {
    private data class WavData(
        val sampleRate: Int,
        val channels: Int,
        val samples: ShortArray,
    )

    private fun parseWav(bytes: ByteArray): WavData? {
        if (bytes.size <= 44) return null
        val isRiff = bytes[0] == 'R'.code.toByte() &&
            bytes[1] == 'I'.code.toByte() &&
            bytes[2] == 'F'.code.toByte() &&
            bytes[3] == 'F'.code.toByte()
        if (!isRiff) return null

        val header = ByteBuffer.wrap(bytes, 0, 44).order(ByteOrder.LITTLE_ENDIAN)
        val channels = header.getShort(22).toInt().coerceAtLeast(1)
        val sampleRate = header.getInt(24).takeIf { it in 8000..96000 } ?: 24000
        val bitsPerSample = header.getShort(34).toInt()
        if (bitsPerSample != 16) return null

        // Locate the actual data chunk safely
        var pos = 12
        var dataOffset = 44
        var dataSize = bytes.size - 44
        while (pos + 8 <= bytes.size) {
            val chunkId = String(bytes, pos, 4, Charsets.US_ASCII)
            val chunkSize = ByteBuffer.wrap(bytes, pos + 4, 4).order(ByteOrder.LITTLE_ENDIAN).int
            if (chunkId == "data") {
                dataOffset = pos + 8
                dataSize = chunkSize.coerceIn(0, bytes.size - dataOffset)
                break
            }
            pos += 8 + max(0, chunkSize)
        }

        val sampleCount = dataSize / 2
        if (sampleCount <= 0) return null
        val samples = ShortArray(sampleCount)
        val bb = ByteBuffer.wrap(bytes, dataOffset, sampleCount * 2).order(ByteOrder.LITTLE_ENDIAN)
        for (i in 0 until sampleCount) {
            samples[i] = bb.short
        }
        return WavData(sampleRate = sampleRate, channels = channels, samples = samples)
    }

    private fun encodeWav(sampleRate: Int, channels: Int, samples: ShortArray): ByteArray {
        val pcm = ByteArray(samples.size * 2)
        val bb = ByteBuffer.wrap(pcm).order(ByteOrder.LITTLE_ENDIAN)
        for (s in samples) {
            bb.putShort(s)
        }
        return WavAudioUtils.wrapPcmAsWav(pcm, sampleRate = sampleRate, channels = channels, bitsPerSample = 16)
    }

    /**
     * Applies mastering chain (optional silence trim, EQ/reverb preset, soft normalization,
     * and optional fade-in/out) to a 16-bit PCM WAV byte array.
     */
    fun processSpeechWav(wavBytes: ByteArray, options: MasteringOptions): ByteArray {
        val parsed = parseWav(wavBytes) ?: return wavBytes
        var working = parsed.samples
        val sr = parsed.sampleRate
        val ch = parsed.channels

        if (options.autoTrimSilence) {
            working = trimSilence(working, sr, ch)
        }

        val floats = FloatArray(working.size) { working[it] / 32768f }

        when (options.preset) {
            MasteringPreset.CLEAN -> {
                // Mild presence touch & clean normalization
                normalizeAndLimit(floats, targetPeak = 0.89f)
            }

            MasteringPreset.BROADCAST -> {
                applyLowWarmthAndPresence(floats, sr, warmthGain = 0.24f, presenceGain = 0.22f)
                applySoftCompression(floats, threshold = 0.35f, ratio = 2.6f)
                normalizeAndLimit(floats, targetPeak = 0.92f)
            }

            MasteringPreset.WARM_PODCAST -> {
                applyLowWarmthAndPresence(floats, sr, warmthGain = 0.32f, presenceGain = 0.08f)
                applySubtleReverb(floats, sr, wet = 0.08f, decay = 0.28f)
                applySoftCompression(floats, threshold = 0.38f, ratio = 2.2f)
                normalizeAndLimit(floats, targetPeak = 0.90f)
            }

            MasteringPreset.HALL_REVERB -> {
                applyLowWarmthAndPresence(floats, sr, warmthGain = 0.14f, presenceGain = 0.15f)
                applySubtleReverb(floats, sr, wet = 0.22f, decay = 0.42f)
                normalizeAndLimit(floats, targetPeak = 0.88f)
            }
        }

        if (options.fadeInOut) {
            applyFades(floats, sr, ch, fadeInMs = 70, fadeOutMs = 150)
        }

        val out = ShortArray(floats.size) { i ->
            (floats[i].coerceIn(-1f, 1f) * 32767f).toInt().toShort()
        }
        return encodeWav(sr, ch, out)
    }

    /**
     * Trims leading and trailing near-silence while keeping a natural cushion so syllables aren't clipped.
     */
    private fun trimSilence(samples: ShortArray, sampleRate: Int, channels: Int): ShortArray {
        val threshold = 420
        val padFrames = (sampleRate * 0.12).toInt() * channels
        var start = 0
        while (start < samples.size && abs(samples[start].toInt()) < threshold) {
            start++
        }
        var end = samples.size - 1
        while (end > start && abs(samples[end].toInt()) < threshold) {
            end--
        }
        if (start >= end) return samples
        val paddedStart = max(0, start - padFrames)
        val paddedEnd = min(samples.size, end + padFrames)
        // Require at least 0.4s remaining
        val minSamples = (sampleRate * 0.4).toInt() * channels
        if (paddedEnd - paddedStart < minSamples) return samples
        return samples.copyOfRange(paddedStart, paddedEnd)
    }

    private fun applyLowWarmthAndPresence(
        data: FloatArray,
        sampleRate: Int,
        warmthGain: Float,
        presenceGain: Float,
    ) {
        val dt = 1f / sampleRate.toFloat()
        val lowCutoff = 220f
        val lowAlpha = (2f * PI.toFloat() * lowCutoff * dt) / (2f * PI.toFloat() * lowCutoff * dt + 1f)
        val highCutoff = 2200f
        val highAlpha = (2f * PI.toFloat() * highCutoff * dt) / (2f * PI.toFloat() * highCutoff * dt + 1f)

        var lowState = 0f
        var midLowState = 0f
        for (i in data.indices) {
            val x = data[i]
            lowState += lowAlpha * (x - lowState)
            midLowState += highAlpha * (x - midLowState)
            val highPart = x - midLowState
            data[i] = x + lowState * warmthGain + highPart * presenceGain
        }
    }

    private fun applySubtleReverb(data: FloatArray, sampleRate: Int, wet: Float, decay: Float) {
        val d1 = max(1, (sampleRate * 0.037).toInt())
        val d2 = max(1, (sampleRate * 0.063).toInt())
        val d3 = max(1, (sampleRate * 0.091).toInt())
        val buf1 = FloatArray(d1)
        val buf2 = FloatArray(d2)
        val buf3 = FloatArray(d3)
        var i1 = 0
        var i2 = 0
        var i3 = 0

        for (i in data.indices) {
            val x = data[i]
            val r1 = buf1[i1]
            val r2 = buf2[i2]
            val r3 = buf3[i3]
            val echo = (r1 * 0.50f + r2 * 0.33f + r3 * 0.17f)
            buf1[i1] = x + r1 * decay * 0.72f
            buf2[i2] = x + r2 * decay * 0.65f
            buf3[i3] = x + r3 * decay * 0.58f
            i1 = (i1 + 1) % d1
            i2 = (i2 + 1) % d2
            i3 = (i3 + 1) % d3
            data[i] = x * (1f - wet * 0.35f) + echo * wet
        }
    }

    private fun applySoftCompression(data: FloatArray, threshold: Float, ratio: Float) {
        val invRatio = 1f / ratio
        for (i in data.indices) {
            val x = data[i]
            val a = abs(x)
            if (a > threshold) {
                val compressed = threshold + (a - threshold) * invRatio
                data[i] = if (x >= 0f) compressed else -compressed
            }
        }
    }

    private fun normalizeAndLimit(data: FloatArray, targetPeak: Float) {
        var peak = 0.001f
        for (x in data) {
            val a = abs(x)
            if (a > peak) peak = a
        }
        val gain = (targetPeak / peak).coerceIn(0.6f, 2.2f)
        for (i in data.indices) {
            // Smooth tanh soft ceiling prevents harsh digital clipping
            data[i] = tanh((data[i] * gain).toDouble()).toFloat() * 0.96f
        }
    }

    private fun applyFades(data: FloatArray, sampleRate: Int, channels: Int, fadeInMs: Int, fadeOutMs: Int) {
        val inCount = min(data.size / 3, (sampleRate * fadeInMs / 1000) * channels)
        val outCount = min(data.size / 3, (sampleRate * fadeOutMs / 1000) * channels)
        for (i in 0 until inCount) {
            val factor = 0.5f * (1f - cos(PI.toFloat() * i / max(1, inCount)))
            data[i] *= factor
        }
        for (i in 0 until outCount) {
            val idx = data.size - 1 - i
            val factor = 0.5f * (1f - cos(PI.toFloat() * i / max(1, outCount)))
            data[idx] *= factor
        }
    }

    /**
     * Stitches multiple WAV clips into a single seamless WAV episode with a short pause between clips.
     */
    fun stitchWavFiles(files: List<File>, pauseMs: Int = 450): ByteArray {
        val parsedList = files.mapNotNull { file ->
            if (!file.exists()) null else runCatching { parseWav(file.readBytes()) }.getOrNull()
        }
        require(parsedList.isNotEmpty()) { "No valid WAV files to combine." }

        val sr = parsedList.first().sampleRate
        val ch = parsedList.first().channels
        val pauseSamples = (sr * pauseMs / 1000) * ch

        val totalSize = parsedList.sumOf { it.samples.size } + pauseSamples * (parsedList.size - 1)
        val merged = ShortArray(totalSize)
        var cursor = 0
        parsedList.forEachIndexed { idx, wav ->
            val src = wav.samples
            System.arraycopy(src, 0, merged, cursor, src.size)
            cursor += src.size
            if (idx < parsedList.lastIndex) {
                cursor += pauseSamples // ShortArray is already zero-filled (silence)
            }
        }
        return encodeWav(sr, ch, merged)
    }
}
