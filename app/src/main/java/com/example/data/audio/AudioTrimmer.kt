package com.example.data.audio

import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMetadataRetriever
import android.media.MediaMuxer
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.max
import kotlin.math.min

object AudioTrimmer {

    fun getAudioDurationMs(file: File): Long {
        if (!file.exists()) return 0L
        return runCatching {
            if (file.extension.equals("wav", ignoreCase = true)) {
                WavAudioUtils.estimateWavDurationMs(file.readBytes())
            } else {
                val retriever = MediaMetadataRetriever()
                try {
                    retriever.setDataSource(file.absolutePath)
                    retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0L
                } finally {
                    runCatching { retriever.release() }
                }
            }
        }.getOrDefault(0L)
    }

    /**
     * Trims either a PCM WAV file (exact byte slicing) or an M4A/MP4/AAC audio file
     * (lossless MediaExtractor + MediaMuxer) to [startMs, endMs].
     */
    fun trimAudio(
        sourceFile: File,
        startMs: Long,
        endMs: Long,
        outputDir: File,
    ): Result<File> {
        return runCatching {
            require(sourceFile.exists()) { "অডিও ফাইলটি পাওয়া যায়নি / Audio file not found" }
            require(endMs - startMs >= 1_000L) { "অন্তত ১ সেকেন্ড অংশ নির্বাচন করুন / Select at least 1 second" }
            outputDir.mkdirs()

            if (sourceFile.extension.equals("wav", ignoreCase = true)) {
                val raw = sourceFile.readBytes()
                val header = ByteBuffer.wrap(raw, 0, 44).order(ByteOrder.LITTLE_ENDIAN)
                val channels = header.getShort(22).toInt().coerceAtLeast(1)
                val sampleRate = header.getInt(24).takeIf { it in 8000..96000 } ?: 24000
                val bits = header.getShort(34).toInt().takeIf { it in listOf(8, 16) } ?: 16
                val frameBytes = channels * (bits / 8)
                val byteRate = sampleRate * frameBytes

                val startByte = ((startMs * byteRate) / 1000L).toInt().let { (it / frameBytes) * frameBytes }
                val endByte = ((endMs * byteRate) / 1000L).toInt().let { (it / frameBytes) * frameBytes }
                val pcmLen = raw.size - 44
                val safeStart = max(0, min(pcmLen, startByte))
                val safeEnd = max(safeStart + frameBytes, min(pcmLen, endByte))

                val sliced = raw.copyOfRange(44 + safeStart, 44 + safeEnd)
                val outWav = WavAudioUtils.wrapPcmAsWav(sliced, sampleRate, channels, bits)
                val dest = File(outputDir, "trimmed_${System.currentTimeMillis()}.wav")
                dest.writeBytes(outWav)
                return@runCatching dest
            }

            // Lossless M4A/MP4 container trimming using MediaExtractor + MediaMuxer
            val extractor = MediaExtractor()
            val dest = File(outputDir, "trimmed_${System.currentTimeMillis()}.m4a")
            var muxer: MediaMuxer? = null
            try {
                extractor.setDataSource(sourceFile.absolutePath)
                var audioTrackIndex = -1
                var audioFormat: MediaFormat? = null
                for (i in 0 until extractor.trackCount) {
                    val format = extractor.getTrackFormat(i)
                    val mime = format.getString(MediaFormat.KEY_MIME).orEmpty()
                    if (mime.startsWith("audio/")) {
                        audioTrackIndex = i
                        audioFormat = format
                        break
                    }
                }
                require(audioTrackIndex >= 0 && audioFormat != null) { "অডিও ট্র্যাক পাওয়া যায়নি" }

                extractor.selectTrack(audioTrackIndex)
                muxer = MediaMuxer(dest.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
                val muxerTrackIndex = muxer.addTrack(audioFormat)
                muxer.start()

                val startUs = startMs * 1000L
                val endUs = endMs * 1000L
                extractor.seekTo(startUs, MediaExtractor.SEEK_TO_CLOSEST_SYNC)

                val bufferSize = if (audioFormat.containsKey(MediaFormat.KEY_MAX_INPUT_SIZE)) {
                    max(64 * 1024, audioFormat.getInteger(MediaFormat.KEY_MAX_INPUT_SIZE))
                } else {
                    256 * 1024
                }
                val buffer = ByteBuffer.allocate(bufferSize)
                val bufferInfo = MediaCodec.BufferInfo()
                var baseTimeUs = -1L

                while (true) {
                    bufferInfo.offset = 0
                    bufferInfo.size = extractor.readSampleData(buffer, 0)
                    if (bufferInfo.size < 0) break

                    val sampleTimeUs = extractor.sampleTime
                    if (sampleTimeUs > endUs) break
                    if (sampleTimeUs >= startUs) {
                        if (baseTimeUs < 0L) baseTimeUs = sampleTimeUs
                        bufferInfo.presentationTimeUs = (sampleTimeUs - baseTimeUs).coerceAtLeast(0L)
                        bufferInfo.flags = extractor.sampleFlags
                        muxer.writeSampleData(muxerTrackIndex, buffer, bufferInfo)
                    }
                    extractor.advance()
                }
                dest
            } finally {
                runCatching { muxer?.stop() }
                runCatching { muxer?.release() }
                runCatching { extractor.release() }
            }
        }
    }
}
