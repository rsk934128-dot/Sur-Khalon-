package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AudioFile
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ContentCut
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.ai.SUPPORTED_GEMINI_VOICES
import com.example.data.audio.PlaybackState
import com.example.data.audio.RecordingState
import com.example.data.audio.WavAudioUtils
import com.example.ui.AppLanguage
import com.example.ui.VoiceAnalysisUiState
import com.example.ui.VoiceInputMode
import com.example.ui.components.AnimatedGeneratingBars
import com.example.ui.components.LiveAmplitudeWaveform
import com.example.ui.tr
import java.io.File
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddVoiceSheet(
    lang: AppLanguage,
    recordingState: RecordingState,
    selectedSampleFile: File?,
    selectedSampleLabel: String?,
    selectedSampleDurationMs: Long,
    analysisState: VoiceAnalysisUiState,
    playbackState: PlaybackState,
    onDismiss: () -> Unit,
    onStartRecording: () -> Unit,
    onStopRecording: () -> Unit,
    onImportAudioUri: (android.net.Uri) -> Unit,
    onTrimSample: (Long, Long) -> Unit,
    onClearSample: () -> Unit,
    onPreviewSample: (String, String) -> Unit,
    onAnalyzeForReview: (String) -> Unit,
    onGeneratePreview: (String, String, Float, Int) -> Unit,
    onConfirmSave: (String, String, String, Float, Int) -> Unit,
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var voiceName by remember { mutableStateOf("") }
    var inputMode by remember { mutableStateOf(VoiceInputMode.RECORD) }
    var consentChecked by remember { mutableStateOf(false) }
    var micPermissionError by remember { mutableStateOf(false) }

    // Editable review state initialized when analysis completes
    var reviewBaseVoice by remember { mutableStateOf("Kore") }
    var reviewStyleEn by remember { mutableStateOf("") }
    var reviewWarmth by remember { mutableFloatStateOf(0.55f) }
    var reviewPitch by remember { mutableIntStateOf(0) }

    LaunchedEffect(analysisState) {
        if (analysisState is VoiceAnalysisUiState.ReviewReady && reviewStyleEn.isEmpty()) {
            reviewBaseVoice = analysisState.analysis.baseVoiceName
            reviewStyleEn = analysisState.analysis.styleInstructionEn
            voiceName = analysisState.voiceName
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            micPermissionError = false
            onStartRecording()
        } else {
            micPermissionError = true
        }
    }

    val audioPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            onImportAudioUri(uri)
        }
    }

    val samplePreviewKey = "sheet_sample_preview"
    val isPreviewPlaying = playbackState.activeKey == samplePreviewKey && playbackState.isPlaying

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Sheet Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = if (analysisState is VoiceAnalysisUiState.ReviewReady) {
                        tr(lang, "কণ্ঠ প্রিভিউ ও টিউনিং", "Preview & Tune Voice")
                    } else {
                        tr(lang, "নতুন কণ্ঠ বিশ্লেষণ ও ক্লোন", "Analyze & Clone Voice")
                    },
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_add_voice_sheet"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.cd_close),
                    )
                }
            }

            if (analysisState is VoiceAnalysisUiState.ReviewReady) {
                // Step 2: Review, Tune, Generate Preview & Confirm Save!
                val a = analysisState.analysis
                val genPreviewPlaying = playbackState.activeKey == "review_preview_audio" && playbackState.isPlaying
                val origPlaying = playbackState.activeKey == "review_orig_audio" && playbackState.isPlaying

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f)),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.CheckCircle,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "${a.pitchLabel} (${a.estimatedPitchHz} Hz) · ${a.cadenceLabel} · ${a.matchScore}% ${tr(lang, "ম্যাচ", "match")}",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                            )
                        }
                        Text(
                            text = a.toneSummaryBn,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }

                OutlinedTextField(
                    value = voiceName,
                    onValueChange = { voiceName = it },
                    label = { Text(tr(lang, "কণ্ঠের নাম", "Voice Name")) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                )

                Text(
                    text = tr(lang, "ম্যাচিং বেস ভয়েস (পরিবর্তন করতে পারেন)", "Matched Base Voice (Editable)"),
                    style = MaterialTheme.typography.titleSmall,
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    SUPPORTED_GEMINI_VOICES.forEach { v ->
                        FilterChip(
                            selected = reviewBaseVoice == v,
                            onClick = { reviewBaseVoice = v },
                            label = { Text(v) },
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(tr(lang, "উষ্ণতা (Warmth)", "Warmth"), style = MaterialTheme.typography.bodySmall)
                    Text("${(reviewWarmth * 100).roundToInt()}%", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                }
                Slider(value = reviewWarmth, onValueChange = { reviewWarmth = it }, valueRange = 0f..1f)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(tr(lang, "পিচ অফসেট", "Pitch Offset"), style = MaterialTheme.typography.bodySmall)
                    Text(if (reviewPitch > 0) "+$reviewPitch" else "$reviewPitch", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                }
                Slider(
                    value = reviewPitch.toFloat(),
                    onValueChange = { reviewPitch = it.roundToInt() },
                    valueRange = -4f..4f,
                    steps = 7,
                )

                // A/B Preview Before Saving!
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedButton(
                        onClick = {
                            onPreviewSample("review_orig_audio", analysisState.sampleFile.absolutePath)
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("review_play_original_button"),
                    ) {
                        Icon(
                            imageVector = if (origPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(tr(lang, "মূল অডিও", "Original"))
                    }

                    Button(
                        onClick = {
                            if (analysisState.previewFile != null && genPreviewPlaying) {
                                onPreviewSample("review_preview_audio", analysisState.previewFile.absolutePath)
                            } else {
                                onGeneratePreview(reviewBaseVoice, reviewStyleEn, reviewWarmth, reviewPitch)
                            }
                        },
                        enabled = !analysisState.isGeneratingPreview,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.secondary,
                            contentColor = MaterialTheme.colorScheme.onSecondary,
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("generate_preview_before_save_button"),
                    ) {
                        if (analysisState.isGeneratingPreview) {
                            AnimatedGeneratingBars(
                                modifier = Modifier.width(34.dp).height(18.dp),
                                barCount = 6,
                                color = MaterialTheme.colorScheme.onSecondary,
                                secondaryColor = MaterialTheme.colorScheme.onSecondary.copy(alpha = 0.6f),
                            )
                        } else {
                            Icon(
                                imageVector = if (genPreviewPlaying) Icons.Rounded.Pause else Icons.Outlined.AutoAwesome,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(tr(lang, "প্রিভিউ শুনুন", "Preview"))
                        }
                    }
                }

                if (analysisState.previewFile != null) {
                    Text(
                        text = tr(
                            lang,
                            "✓ প্রিভিউ তৈরি হয়েছে—পছন্দ হলে নিচে সংরক্ষণ করুন বা টিউনিং বদলে আবার শুনুন।",
                            "✓ Preview ready—save below or tweak tuning and preview again.",
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary,
                    )
                }

                analysisState.previewError?.let { err ->
                    Text(err, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                }

                Button(
                    onClick = {
                        onConfirmSave(voiceName, reviewBaseVoice, reviewStyleEn, reviewWarmth, reviewPitch)
                    },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("confirm_save_voice_button"),
                ) {
                    Icon(Icons.Outlined.CheckCircle, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = tr(lang, "প্রোফাইল সংরক্ষণ করুন", "Save Voice Profile"),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                    )
                }
            } else {
                // Step 1: Record or Upload sample
                OutlinedTextField(
                    value = voiceName,
                    onValueChange = { voiceName = it },
                    label = { Text(tr(lang, "কণ্ঠের নাম", "Voice Name")) },
                    placeholder = { Text(tr(lang, "যেমন: আমার কণ্ঠ, রাফির ভয়েস", "e.g. My Voice, Rafi")) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("voice_name_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                    ),
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    val modes = listOf(
                        VoiceInputMode.RECORD to (tr(lang, "সরাসরি রেকর্ড", "Record Live") to Icons.Outlined.Mic),
                        VoiceInputMode.UPLOAD to (tr(lang, "ফাইল আপলোড", "Upload File") to Icons.Outlined.AudioFile),
                    )
                    modes.forEach { (mode, meta) ->
                        val selected = inputMode == mode
                        Surface(
                            onClick = { inputMode = mode },
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer,
                            border = BorderStroke(
                                1.dp,
                                if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("voice_mode_${mode.name.lowercase()}"),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                            ) {
                                Icon(
                                    imageVector = meta.second,
                                    contentDescription = null,
                                    tint = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = meta.first,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }

                if (inputMode == VoiceInputMode.RECORD) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(
                            1.dp,
                            if (recordingState.isRecording) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.outlineVariant,
                        ),
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = tr(lang, "সেরা ফলের জন্য স্বাভাবিকভাবে পড়ুন:", "Read naturally for best accuracy:"),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.secondary,
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = tr(
                                        lang,
                                        "“আসসালামু আলাইকুম, আমি আমার নিজস্ব কণ্ঠে কথা বলছি। আজকের দিনটি বেশ সুন্দর এবং আমি চাই আমার কণ্ঠের স্বাভাবিক ছন্দ ও উষ্ণতা নিখুঁতভাবে তৈরি হোক।”",
                                        "\"Hello, this is my natural speaking voice. Today is a wonderful day, and I want my tone, rhythm, and warmth to shine clearly.\"",
                                    ),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }

                            LiveAmplitudeWaveform(
                                amplitudes = recordingState.amplitudes,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp),
                                activeColor = if (recordingState.isRecording) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary,
                            )

                            Text(
                                text = WavAudioUtils.formatDurationMs(recordingState.elapsedMs),
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = MaterialTheme.typography.labelSmall.fontFamily
                                ),
                                color = if (recordingState.isRecording) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant,
                            )

                            if (micPermissionError) {
                                Text(
                                    text = tr(lang, "মাইক্রোফোন অনুমতি ছাড়া রেকর্ড করা যাবে না।", "Microphone permission is required to record."),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error,
                                )
                            }
                            recordingState.errorMessage?.let { err ->
                                Text(err, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                            }

                            Button(
                                onClick = {
                                    if (recordingState.isRecording) {
                                        onStopRecording()
                                    } else {
                                        val hasPermission = ContextCompat.checkSelfPermission(
                                            context,
                                            Manifest.permission.RECORD_AUDIO,
                                        ) == PackageManager.PERMISSION_GRANTED
                                        if (hasPermission) {
                                            micPermissionError = false
                                            onStartRecording()
                                        } else {
                                            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                        }
                                    }
                                },
                                shape = RoundedCornerShape(99.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (recordingState.isRecording) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary,
                                    contentColor = if (recordingState.isRecording) MaterialTheme.colorScheme.onTertiary else MaterialTheme.colorScheme.onPrimary,
                                ),
                                modifier = Modifier
                                    .height(52.dp)
                                    .testTag("record_toggle_button"),
                            ) {
                                Icon(
                                    imageVector = if (recordingState.isRecording) Icons.Rounded.Stop else Icons.Outlined.Mic,
                                    contentDescription = null,
                                    modifier = Modifier.size(22.dp),
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (recordingState.isRecording) tr(lang, "থামান", "Stop") else tr(lang, "রেকর্ডিং শুরু", "Start Recording"),
                                    style = MaterialTheme.typography.labelLarge,
                                )
                            }
                        }
                    }
                } else {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.secondaryContainer),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.AudioFile,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(28.dp),
                                )
                            }
                            Text(
                                text = tr(lang, "WAV, MP3, M4A বা OGG ফরম্যাটের ১০–৩০ সেকেন্ডের পরিষ্কার ক্লিপ আপলোড করুন।", "Upload a clear 10–30 second WAV, MP3, M4A, or OGG voice clip."),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            OutlinedButton(
                                onClick = { audioPickerLauncher.launch(arrayOf("audio/*")) },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("pick_audio_file_button"),
                            ) {
                                Icon(Icons.Outlined.AudioFile, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(tr(lang, "অডিও ফাইল নির্বাচন করুন", "Choose Audio File"))
                            }
                        }
                    }
                }

                AnimatedVisibility(visible = selectedSampleFile != null) {
                    if (selectedSampleFile != null) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f)),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    IconButton(
                                        onClick = { onPreviewSample(samplePreviewKey, selectedSampleFile.absolutePath) },
                                        modifier = Modifier.testTag("preview_sample_button"),
                                    ) {
                                        Icon(
                                            imageVector = if (isPreviewPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                            contentDescription = stringResource(R.string.cd_play_pause),
                                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = selectedSampleLabel ?: tr(lang, "অডিও নমুনা প্রস্তুত", "Audio sample ready"),
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = buildString {
                                                append("${(selectedSampleFile.length() / 1024).coerceAtLeast(1)} KB")
                                                if (selectedSampleDurationMs > 0L) {
                                                    append(" · ${WavAudioUtils.formatDurationMs(selectedSampleDurationMs)}")
                                                }
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f),
                                        )
                                    }
                                    IconButton(onClick = onClearSample, modifier = Modifier.testTag("clear_sample_button")) {
                                        Icon(
                                            imageVector = Icons.Rounded.DeleteOutline,
                                            contentDescription = stringResource(R.string.cd_delete),
                                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                        )
                                    }
                                }
                            }

                            if (selectedSampleDurationMs >= 2_000L) {
                                val maxMs = selectedSampleDurationMs.toFloat()
                                var trimRange by remember(selectedSampleFile.absolutePath, selectedSampleDurationMs) {
                                    mutableStateOf(0f..maxMs)
                                }
                                val startMs = trimRange.start.toLong().coerceIn(0L, selectedSampleDurationMs)
                                val endMs = trimRange.endInclusive.toLong().coerceIn(startMs, selectedSampleDurationMs)
                                val canApplyTrim = (endMs - startMs) >= 1_000L && (startMs > 250L || endMs < selectedSampleDurationMs - 250L)

                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainer,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(
                                                    imageVector = Icons.Outlined.ContentCut,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(16.dp),
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = tr(lang, "নমুনা ট্রিম করুন", "Trim Sample"),
                                                    style = MaterialTheme.typography.labelLarge,
                                                )
                                            }
                                            Text(
                                                text = "${WavAudioUtils.formatDurationMs(startMs)} – ${WavAudioUtils.formatDurationMs(endMs)}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.secondary,
                                            )
                                        }
                                        RangeSlider(
                                            value = trimRange,
                                            onValueChange = { trimRange = it },
                                            valueRange = 0f..maxMs,
                                            colors = SliderDefaults.colors(
                                                thumbColor = MaterialTheme.colorScheme.primary,
                                                activeTrackColor = MaterialTheme.colorScheme.primary,
                                                inactiveTrackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                            ),
                                            track = { sliderState ->
                                                SliderDefaults.Track(
                                                    rangeSliderState = sliderState,
                                                    modifier = Modifier.height(6.dp),
                                                    thumbTrackGapSize = 4.dp,
                                                    drawStopIndicator = null,
                                                    colors = SliderDefaults.colors(
                                                        activeTrackColor = MaterialTheme.colorScheme.primary,
                                                        inactiveTrackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                                    ),
                                                )
                                            },
                                            modifier = Modifier.testTag("sample_trim_slider"),
                                        )
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Text(
                                                text = "${tr(lang, "দৈর্ঘ্য:", "Selection:")} ${WavAudioUtils.formatDurationMs(endMs - startMs)}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                            OutlinedButton(
                                                onClick = { onTrimSample(startMs, endMs) },
                                                enabled = canApplyTrim,
                                                shape = RoundedCornerShape(12.dp),
                                                border = BorderStroke(
                                                    1.dp,
                                                    if (canApplyTrim) MaterialTheme.colorScheme.primary
                                                    else MaterialTheme.colorScheme.outlineVariant,
                                                ),
                                                colors = ButtonDefaults.outlinedButtonColors(
                                                    contentColor = MaterialTheme.colorScheme.primary,
                                                    disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                                ),
                                                modifier = Modifier
                                                    .height(48.dp)
                                                    .testTag("apply_trim_button"),
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Outlined.ContentCut,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(16.dp),
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(tr(lang, "ট্রিম করুন", "Trim"))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Surface(
                    onClick = { consentChecked = !consentChecked },
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier.testTag("consent_row"),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(end = 12.dp, top = 4.dp, bottom = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Checkbox(
                            checked = consentChecked,
                            onCheckedChange = { consentChecked = it },
                            modifier = Modifier.testTag("consent_checkbox"),
                        )
                        Text(
                            text = tr(
                                lang,
                                "আমি নিশ্চিত করছি যে এটি আমার নিজস্ব কণ্ঠ অথবা আমার কাছে এই কণ্ঠ ব্যবহারের স্পষ্ট অনুমতি রয়েছে।",
                                "I confirm this is my own voice or I have explicit permission to use it.",
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                if (analysisState is VoiceAnalysisUiState.Error) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.errorContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.45f)),
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.Top,
                        ) {
                            Icon(
                                Icons.Outlined.ErrorOutline,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(20.dp).padding(top = 2.dp),
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = analysisState.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                            )
                        }
                    }
                }

                val isAnalyzing = analysisState is VoiceAnalysisUiState.Analyzing
                Button(
                    onClick = { onAnalyzeForReview(voiceName) },
                    enabled = !isAnalyzing && selectedSampleFile != null && voiceName.isNotBlank() && consentChecked && !recordingState.isRecording,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("analyze_voice_button"),
                    shape = RoundedCornerShape(16.dp),
                ) {
                    if (isAnalyzing) {
                        AnimatedGeneratingBars(
                            modifier = Modifier.width(48.dp).height(22.dp),
                            barCount = 8,
                            color = MaterialTheme.colorScheme.onPrimary,
                            secondaryColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.6f),
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(tr(lang, "বিশ্লেষণ হচ্ছে...", "Analyzing voice..."), style = MaterialTheme.typography.labelLarge)
                    } else {
                        Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(tr(lang, "বিশ্লেষণ ও প্রিভিউ করুন", "Analyze & Preview"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
