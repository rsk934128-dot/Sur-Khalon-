package com.example.data.audio

import android.content.Context
import android.media.MediaRecorder
import android.os.Build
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
import kotlin.math.min

private const val TAG = "AudioRecorderManager"

data class RecordingState(
    val isRecording: Boolean = false,
    val elapsedMs: Long = 0L,
    val amplitudes: List<Float> = emptyList(),
    val recordedFile: File? = null,
    val errorMessage: String? = null,
)

class AudioRecorderManager(private val context: Context) {
    private var recorder: MediaRecorder? = null
    private var outputFile: File? = null
    private var meterJob: Job? = null
    private val scope = CoroutineScope(Dispatchers.Main.immediate)

    private val _state = MutableStateFlow(RecordingState())
    val state: StateFlow<RecordingState> = _state.asStateFlow()

    fun startRecording(maxDurationMs: Long = 30_000L): Boolean {
        stopRecording()
        return try {
            val dir = File(context.filesDir, "audio/samples").apply { mkdirs() }
            val target = File(dir, "voice_sample_${System.currentTimeMillis()}.m4a")
            outputFile = target

            val mediaRecorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }

            mediaRecorder.apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setAudioEncodingBitRate(96_000)
                setAudioSamplingRate(24_000)
                setAudioChannels(1)
                setMaxDuration(maxDurationMs.toInt())
                setOutputFile(target.absolutePath)
                setOnInfoListener { _, what, _ ->
                    if (what == MediaRecorder.MEDIA_RECORDER_INFO_MAX_DURATION_REACHED) {
                        stopRecording()
                    }
                }
                prepare()
                start()
            }

            recorder = mediaRecorder
            val startTime = System.currentTimeMillis()
            val bars = ArrayDeque<Float>()
            _state.value = RecordingState(isRecording = true, elapsedMs = 0L, amplitudes = emptyList())

            meterJob = scope.launch {
                while (isActive && recorder != null) {
                    val elapsed = System.currentTimeMillis() - startTime
                    val amp = runCatching { recorder?.maxAmplitude ?: 0 }.getOrDefault(0)
                    val normalized = min(1f, (amp / 18_000f)).coerceAtLeast(0.08f)
                    bars.addLast(normalized)
                    if (bars.size > 40) bars.removeFirst()
                    _state.value = _state.value.copy(
                        isRecording = true,
                        elapsedMs = elapsed,
                        amplitudes = bars.toList(),
                        errorMessage = null,
                    )
                    delay(80L)
                }
            }
            true
        } catch (e: Exception) {
            Log.e(TAG, "Failed to start audio recording", e)
            cleanupRecorder()
            _state.value = RecordingState(
                isRecording = false,
                errorMessage = "মাইক্রোফোন চালু করা যায়নি: ${e.localizedMessage ?: "অজানা ত্রুটি"}",
            )
            false
        }
    }

    fun stopRecording(): File? {
        val activeRecorder = recorder
        val file = outputFile
        meterJob?.cancel()
        meterJob = null

        if (activeRecorder == null) {
            return null
        }

        val elapsed = _state.value.elapsedMs
        return try {
            activeRecorder.stop()
            activeRecorder.release()
            recorder = null
            val validFile = file?.takeIf { it.exists() && it.length() > 512L }
            _state.value = _state.value.copy(
                isRecording = false,
                elapsedMs = elapsed,
                recordedFile = validFile,
                errorMessage = if (validFile == null) "অডিওটি খুবই ছোট হয়েছে, আবার চেষ্টা করুন।" else null,
            )
            validFile
        } catch (e: Exception) {
            Log.e(TAG, "Error stopping audio recording", e)
            runCatching { activeRecorder.release() }
            recorder = null
            runCatching { file?.delete() }
            _state.value = RecordingState(
                isRecording = false,
                errorMessage = "রেকর্ডিং সংরক্ষণ করা যায়নি, অনুগ্রহ করে অন্তত ২ সেকেন্ড রেকর্ড করুন।",
            )
            null
        }
    }

    fun clearRecordedFile() {
        stopRecording()
        _state.value = RecordingState()
    }

    private fun cleanupRecorder() {
        meterJob?.cancel()
        meterJob = null
        runCatching { recorder?.release() }
        recorder = null
    }

    fun release() {
        cleanupRecorder()
    }
}
