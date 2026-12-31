package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CompareArrows
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.DriveFileRenameOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.Forward5
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Replay5
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material.icons.rounded.Refresh
import com.example.BuildConfig
import com.example.R
import com.example.getCurrentAppCheckDebugToken
import com.example.getFirebaseDiagnosticInfo
import com.example.isAppCheckErrorMessage
import com.example.isValidDebugTokenUuid
import com.example.restartAppProcess
import com.example.saveAppCheckDebugToken
import com.example.testAppCheckToken
import com.example.data.audio.BACKGROUND_MUSIC_TRACKS
import com.example.data.audio.MasteringOptions
import com.example.data.audio.MasteringPreset
import com.example.data.audio.PlaybackState
import com.example.data.audio.WavAudioUtils
import com.example.data.local.GeneratedClipEntity
import com.example.data.local.VoiceProfileEntity
import com.example.ui.AppLanguage
import com.example.ui.tr
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun voiceAccentColor(index: Int): Color {
    return when (abs(index) % 4) {
        0 -> MaterialTheme.colorScheme.primary
        1 -> MaterialTheme.colorScheme.secondary
        2 -> MaterialTheme.colorScheme.tertiary
        else -> MaterialTheme.colorScheme.primary.copy(alpha = 0.85f)
    }
}

@Composable
fun VoiceAvatarBadge(
    accentColorIndex: Int,
    modifier: Modifier = Modifier,
    sizeDp: Int = 44,
) {
    val accent = voiceAccentColor(accentColorIndex)
    Box(
        modifier = modifier
            .size(sizeDp.dp)
            .clip(CircleShape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        accent.copy(alpha = 0.30f),
                        accent.copy(alpha = 0.10f),
                    )
                )
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Outlined.GraphicEq,
            contentDescription = null,
            tint = accent,
            modifier = Modifier.size((sizeDp * 0.52f).dp),
        )
    }
}

@Composable
fun AnimatedGeneratingBars(
    modifier: Modifier = Modifier,
    barCount: Int = 20,
    color: Color = MaterialTheme.colorScheme.primary,
    secondaryColor: Color = MaterialTheme.colorScheme.secondary,
) {
    val infiniteTransition = rememberInfiniteTransition(label = "generating_waves")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (Math.PI * 2).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "wave_phase",
    )

    Canvas(modifier = modifier) {
        val spacing = size.width / barCount
        val barWidth = spacing * 0.54f
        val centerY = size.height / 2f

        for (i in 0 until barCount) {
            val t = i.toFloat() / barCount
            val wave = (sin(phase + t * 8f) * 0.5f + 0.5f)
            val wave2 = (sin(phase * 1.4f - t * 5f) * 0.5f + 0.5f)
            val normalized = (0.22f + (wave * 0.5f + wave2 * 0.28f)).coerceIn(0.18f, 0.96f)
            val barHeight = size.height * normalized
            val barColor = if (i % 2 == 0) color else secondaryColor
            drawRoundRect(
                color = barColor,
                topLeft = Offset(x = i * spacing + (spacing - barWidth) / 2f, y = centerY - barHeight / 2f),
                size = Size(width = barWidth, height = barHeight),
                cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f),
            )
        }
    }
}

@Composable
fun LiveAmplitudeWaveform(
    amplitudes: List<Float>,
    modifier: Modifier = Modifier,
    activeColor: Color = MaterialTheme.colorScheme.primary,
    trackColor: Color = MaterialTheme.colorScheme.outlineVariant,
) {
    Canvas(modifier = modifier) {
        val barCount = 40
        val spacing = size.width / barCount
        val barWidth = spacing * 0.52f
        val centerY = size.height / 2f

        val padded = if (amplitudes.size >= barCount) {
            amplitudes.takeLast(barCount)
        } else {
            List(barCount - amplitudes.size) { 0.08f } + amplitudes
        }

        padded.forEachIndexed { i, amp ->
            val h = (size.height * amp.coerceIn(0.08f, 1f)).coerceAtLeast(4.dp.toPx())
            val isLive = i >= barCount - amplitudes.size
            drawRoundRect(
                color = if (isLive) activeColor else trackColor,
                topLeft = Offset(x = i * spacing + (spacing - barWidth) / 2f, y = centerY - h / 2f),
                size = Size(width = barWidth, height = h),
                cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f),
            )
        }
    }
}

@Composable
fun InteractiveWaveformBar(
    peaks: List<Float>,
    progress: Float,
    isActive: Boolean,
    onSeek: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val activeColor = MaterialTheme.colorScheme.primary
    val inactiveColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
    val glowColor = MaterialTheme.colorScheme.secondary

    Canvas(
        modifier = modifier
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    if (size.width > 0) {
                        onSeek((offset.x / size.width.toFloat()).coerceIn(0f, 1f))
                    }
                }
            }
    ) {
        val count = peaks.size.coerceAtLeast(1)
        val spacing = size.width / count
        val barWidth = spacing * 0.54f
        val centerY = size.height / 2f

        peaks.forEachIndexed { i, peak ->
            val fraction = (i + 0.5f) / count
            val barHeight = (size.height * peak.coerceIn(0.14f, 1f)).coerceAtLeast(4.dp.toPx())
            val color = when {
                isActive && fraction <= progress -> if (i % 5 == 0) glowColor else activeColor
                else -> inactiveColor
            }
            drawRoundRect(
                color = color,
                topLeft = Offset(x = i * spacing + (spacing - barWidth) / 2f, y = centerY - barHeight / 2f),
                size = Size(width = barWidth, height = barHeight),
                cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f),
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BackgroundMusicMixerCard(
    lang: AppLanguage,
    selectedTrackId: String,
    volume: Float,
    onSelectTrack: (String) -> Unit,
    onVolumeChange: (Float) -> Unit,
    playbackState: PlaybackState = PlaybackState(),
    onPreviewTrack: ((String) -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val isPreviewPlaying = selectedTrackId != "none" &&
        playbackState.activeKey == "music_preview_$selectedTrackId" &&
        playbackState.isPlaying

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.MusicNote,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = tr(lang, "ব্যাকগ্রাউন্ড মিউজিক মিক্স", "Background Music Mix"),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                if (onPreviewTrack != null && selectedTrackId != "none") {
                    IconButton(
                        onClick = { onPreviewTrack(selectedTrackId) },
                        modifier = Modifier.testTag("preview_music_track_button"),
                    ) {
                        Icon(
                            imageVector = if (isPreviewPlaying) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                            contentDescription = tr(lang, "মিউজিক প্রিভিউ", "Preview music track"),
                            tint = if (isPreviewPlaying) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                BACKGROUND_MUSIC_TRACKS.forEach { track ->
                    val selected = selectedTrackId == track.id
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectTrack(track.id) },
                        label = { Text(tr(lang, track.labelBn, track.labelEn)) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        ),
                        modifier = Modifier.testTag("music_track_${track.id}"),
                    )
                }
            }
            if (selectedTrackId != "none") {
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = tr(lang, "মিউজিক ভলিউম", "Music Volume"),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = "${(volume / 0.45f * 100f).roundToInt()}%",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary,
                    )
                }
                Slider(
                    value = volume,
                    onValueChange = onVolumeChange,
                    valueRange = 0.05f..0.45f,
                    modifier = Modifier.testTag("music_volume_slider"),
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MasteringEffectsCard(
    lang: AppLanguage,
    options: MasteringOptions,
    onSelectPreset: (MasteringPreset) -> Unit,
    onToggleAutoTrim: () -> Unit,
    onToggleFade: () -> Unit,
    onToggleSmartDucking: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Equalizer,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = tr(lang, "স্টুডিও মাস্টারিং ও সাউন্ড ইফেক্ট", "Studio Mastering & Effects"),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                MasteringPreset.entries.forEach { preset ->
                    val selected = options.preset == preset
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectPreset(preset) },
                        label = { Text(tr(lang, preset.labelBn, preset.labelEn)) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        ),
                        modifier = Modifier.testTag("mastering_preset_${preset.id}"),
                    )
                }
            }

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                FilterChip(
                    selected = options.smartDucking,
                    onClick = onToggleSmartDucking,
                    label = { Text(tr(lang, "স্মার্ট ডাকিং", "Smart Ducking")) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    ),
                    modifier = Modifier.testTag("toggle_smart_ducking"),
                )
                FilterChip(
                    selected = options.autoTrimSilence,
                    onClick = onToggleAutoTrim,
                    label = { Text(tr(lang, "নীরবতা ট্রিম", "Auto Trim Silence")) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    ),
                    modifier = Modifier.testTag("toggle_auto_trim_silence"),
                )
                FilterChip(
                    selected = options.fadeInOut,
                    onClick = onToggleFade,
                    label = { Text(tr(lang, "ফেড ইন/আউট", "Fade In/Out")) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    ),
                    modifier = Modifier.testTag("toggle_fade_in_out"),
                )
            }
        }
    }
}

@Composable
fun VoiceComparisonCard(
    lang: AppLanguage,
    voice: VoiceProfileEntity,
    generatedClip: GeneratedClipEntity,
    playbackState: PlaybackState,
    onPlayOriginal: () -> Unit,
    onPlayGenerated: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val origPath = voice.sampleFilePath ?: return
    if (origPath.isBlank()) return
    val origPlaying = playbackState.activeKey == "compare_orig_${voice.id}" && playbackState.isPlaying
    val genPlaying = playbackState.activeKey == "clip_${generatedClip.id}" && playbackState.isPlaying

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f)),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.CompareArrows,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = tr(lang, "মূল বনাম তৈরি কণ্ঠের তুলনা", "Compare Original vs Generated"),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Surface(
                    onClick = onPlayOriginal,
                    shape = RoundedCornerShape(14.dp),
                    color = if (origPlaying) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, if (origPlaying) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("compare_original_button"),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            imageVector = if (origPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = tr(lang, "মূল নমুনা", "Original"),
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
                Surface(
                    onClick = onPlayGenerated,
                    shape = RoundedCornerShape(14.dp),
                    color = if (genPlaying) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, if (genPlaying) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("compare_generated_button"),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            imageVector = if (genPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = tr(lang, "তৈরি ভয়েস", "Generated"),
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SynthesizedClipPlayerCard(
    clip: GeneratedClipEntity,
    playbackState: PlaybackState,
    lang: AppLanguage = AppLanguage.BN,
    onTogglePlay: () -> Unit,
    onSeek: (Float) -> Unit,
    onShare: () -> Unit,
    onCopyScript: () -> Unit,
    onSaveToDownloads: (() -> Unit)? = null,
    onToggleFavorite: (() -> Unit)? = null,
    onReuseInStudio: (() -> Unit)? = null,
    onRename: (() -> Unit)? = null,
    onCycleSpeed: (() -> Unit)? = null,
    onSkipBy: ((Long) -> Unit)? = null,
    onToggleLoop: (() -> Unit)? = null,
    onRemaster: (() -> Unit)? = null,
    onDelete: (() -> Unit)? = null,
    selectionMode: Boolean = false,
    isSelected: Boolean = false,
    onToggleSelect: (() -> Unit)? = null,
    showWaveBackdrop: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val clipKey = "clip_${clip.id}"
    val isCurrent = playbackState.activeKey == clipKey
    val isPlaying = isCurrent && playbackState.isPlaying
    val peaks = WavAudioUtils.csvToPeaks(clip.waveformCsv, 36)
    val displayDurationMs = if (isCurrent && playbackState.durationMs > 0L) playbackState.durationMs else clip.durationMs
    val displayPositionMs = if (isCurrent) playbackState.positionMs else 0L
    val progress = if (isCurrent) playbackState.progress else 0f

    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_clone_waves)
    } else {
        null
    }

    val musicLabel = BACKGROUND_MUSIC_TRACKS.firstOrNull { it.id == clip.musicTrackId }
        ?.takeIf { it.id != "none" }
        ?.let { tr(lang, it.labelBn, it.labelEn) }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(
            width = 1.dp,
            color = if (isPlaying) MaterialTheme.colorScheme.primary.copy(alpha = 0.65f)
            else MaterialTheme.colorScheme.outlineVariant,
        ),
        tonalElevation = 2.dp,
    ) {
        Box {
            if (showWaveBackdrop) {
                AsyncImage(
                    model = R.drawable.img_clone_waves,
                    contentDescription = null,
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    alpha = 0.24f,
                    modifier = Modifier
                        .matchParentSize()
                        .clip(RoundedCornerShape(22.dp)),
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f),
                    ) {
                        if (selectionMode && onToggleSelect != null) {
                            Checkbox(
                                checked = isSelected,
                                onCheckedChange = { onToggleSelect() },
                                modifier = Modifier.testTag("select_clip_checkbox_${clip.id}"),
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            isPlaying -> MaterialTheme.colorScheme.secondary
                                            clip.isDialogue -> MaterialTheme.colorScheme.tertiary
                                            else -> MaterialTheme.colorScheme.primary
                                        }
                                    )
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                        }
                        val hasCustomTitle = clip.customTitle.isNotBlank()
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (hasCustomTitle) clip.customTitle else clip.voiceName,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            if (hasCustomTitle) {
                                Text(
                                    text = clip.voiceName,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(99.dp),
                        color = if (clip.isDialogue) {
                            MaterialTheme.colorScheme.tertiaryContainer
                        } else {
                            MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f)
                        },
                    ) {
                        Text(
                            text = buildString {
                                append(clip.toneLabelBn)
                                append(" · ")
                                append(clip.paceLabelBn)
                                if (clip.masteringPresetId != "clean") {
                                    val p = MasteringPreset.fromId(clip.masteringPresetId)
                                    append(" · ")
                                    append(tr(lang, p.labelBn, p.labelEn))
                                }
                                if (musicLabel != null) append(" · ♪")
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = if (clip.isDialogue) {
                                MaterialTheme.colorScheme.onTertiaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSecondaryContainer
                            },
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = clip.scriptText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = if (clip.isDialogue) 4 else 3,
                    overflow = TextOverflow.Ellipsis,
                )

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        onClick = onTogglePlay,
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .size(50.dp)
                            .testTag("play_clip_${clip.id}"),
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = stringResource(R.string.cd_play_pause),
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(28.dp),
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        InteractiveWaveformBar(
                            peaks = peaks,
                            progress = progress,
                            isActive = isCurrent,
                            onSeek = onSeek,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(38.dp),
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = WavAudioUtils.formatDurationMs(displayPositionMs),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = WavAudioUtils.formatDurationMs(displayDurationMs),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    if (onSkipBy != null || onToggleLoop != null || onCycleSpeed != null) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (onSkipBy != null) {
                                    IconButton(
                                        onClick = { onSkipBy(-5_000L) },
                                        enabled = isCurrent,
                                        modifier = Modifier.testTag("skip_back_5_${clip.id}"),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Replay5,
                                            contentDescription = tr(lang, "৫ সেকেন্ড পিছনে", "Back 5 seconds"),
                                            modifier = Modifier.size(22.dp),
                                        )
                                    }
                                    IconButton(
                                        onClick = { onSkipBy(5_000L) },
                                        enabled = isCurrent,
                                        modifier = Modifier.testTag("skip_fwd_5_${clip.id}"),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Forward5,
                                            contentDescription = tr(lang, "৫ সেকেন্ড সামনে", "Forward 5 seconds"),
                                            modifier = Modifier.size(22.dp),
                                        )
                                    }
                                }
                                if (onToggleLoop != null) {
                                    IconButton(
                                        onClick = onToggleLoop,
                                        modifier = Modifier.testTag("loop_clip_${clip.id}"),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Repeat,
                                            contentDescription = tr(lang, "লুপ চালু/বন্ধ", "Toggle loop"),
                                            tint = if (playbackState.isLooping) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(20.dp),
                                        )
                                    }
                                }
                            }
                            if (onCycleSpeed != null) {
                                val speedLabel = if (playbackState.speed % 1f == 0f) {
                                    "${playbackState.speed.toInt()}.0x"
                                } else {
                                    "${playbackState.speed}x"
                                }
                                Surface(
                                    onClick = onCycleSpeed,
                                    shape = RoundedCornerShape(99.dp),
                                    color = if (playbackState.speed != 1.0f) {
                                        MaterialTheme.colorScheme.secondaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.surfaceContainerHigh
                                    },
                                    border = BorderStroke(
                                        1.dp,
                                        if (playbackState.speed != 1.0f) {
                                            MaterialTheme.colorScheme.secondary
                                        } else {
                                            MaterialTheme.colorScheme.outlineVariant
                                        },
                                    ),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("playback_speed_chip_${clip.id}"),
                                ) {
                                    Text(
                                        text = speedLabel,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (playbackState.speed != 1.0f) {
                                            MaterialTheme.colorScheme.onSecondaryContainer
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        },
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (onRename != null) {
                            IconButton(
                                onClick = onRename,
                                modifier = Modifier.testTag("rename_clip_${clip.id}"),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.DriveFileRenameOutline,
                                    contentDescription = tr(lang, "নাম পরিবর্তন করুন", "Rename clip"),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                        if (onRemaster != null) {
                            IconButton(
                                onClick = onRemaster,
                                modifier = Modifier.testTag("remaster_clip_${clip.id}"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoFixHigh,
                                    contentDescription = tr(lang, "রি-মাস্টার করুন", "Re-master clip"),
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                        if (onToggleFavorite != null) {
                            IconButton(
                                onClick = onToggleFavorite,
                                modifier = Modifier.testTag("fav_clip_${clip.id}"),
                            ) {
                                Icon(
                                    imageVector = if (clip.isFavorite) Icons.Rounded.Star else Icons.Outlined.StarBorder,
                                    contentDescription = tr(lang, "প্রিয়তে যোগ করুন", "Toggle favorite"),
                                    tint = if (clip.isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(21.dp),
                                )
                            }
                        }
                        if (onReuseInStudio != null) {
                            IconButton(
                                onClick = onReuseInStudio,
                                modifier = Modifier.testTag("reuse_clip_${clip.id}"),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Edit,
                                    contentDescription = tr(lang, "স্টুডিওতে ব্যবহার করুন", "Reuse in Studio"),
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                        IconButton(
                            onClick = onCopyScript,
                            modifier = Modifier.testTag("copy_clip_${clip.id}"),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.ContentCopy,
                                contentDescription = stringResource(R.string.cd_copy_script),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        if (onSaveToDownloads != null) {
                            IconButton(
                                onClick = onSaveToDownloads,
                                modifier = Modifier.testTag("download_clip_${clip.id}"),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Download,
                                    contentDescription = tr(lang, "Downloads এ সেভ করুন", "Save to Downloads"),
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(21.dp),
                                )
                            }
                        }
                        IconButton(
                            onClick = onShare,
                            modifier = Modifier.testTag("share_clip_${clip.id}"),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Share,
                                contentDescription = stringResource(R.string.cd_share),
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        if (onDelete != null) {
                            IconButton(
                                onClick = onDelete,
                                modifier = Modifier.testTag("delete_clip_${clip.id}"),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.DeleteOutline,
                                    contentDescription = stringResource(R.string.cd_delete),
                                    tint = MaterialTheme.colorScheme.error.copy(alpha = 0.9f),
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AiErrorCard(
    message: String,
    lang: AppLanguage,
    modifier: Modifier = Modifier,
) {
    val showAppCheckHelp = BuildConfig.DEBUG && isAppCheckErrorMessage(message)
    var showTokenDialog by remember { mutableStateOf(false) }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.errorContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.45f)),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(verticalAlignment = Alignment.Top) {
                Icon(
                    imageVector = Icons.Outlined.ErrorOutline,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier
                        .padding(top = 2.dp)
                        .size(22.dp),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.weight(1f),
                )
            }
            if (showAppCheckHelp) {
                OutlinedButton(
                    onClick = { showTokenDialog = true },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.55f)),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("fix_app_check_button"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Key,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = tr(lang, "App Check সেটআপ", "Fix App Check"),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                    )
                }
            }
        }
    }

    if (showTokenDialog) {
        AppCheckDebugTokenDialog(
            lang = lang,
            onDismiss = { showTokenDialog = false },
        )
    }
}

@Composable
fun AppCheckDebugTokenDialog(
    lang: AppLanguage,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val diagInfo = remember { getFirebaseDiagnosticInfo(context) }
    val currentToken = remember { getCurrentAppCheckDebugToken(context).orEmpty() }
    var inputToken by remember { mutableStateOf(currentToken) }
    var isTesting by remember { mutableStateOf(false) }
    var testResultOk by remember { mutableStateOf<Boolean?>(null) }
    var testResultMessage by remember { mutableStateOf<String?>(null) }
    val trimmedInput = inputToken.trim()
    val hasValidUuid = trimmedInput.isEmpty() || isValidDebugTokenUuid(trimmedInput)

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Outlined.Key,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
            )
        },
        title = {
            Text(tr(lang, "Firebase App Check সেটআপ", "Firebase App Check Setup"))
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = tr(
                        lang,
                        "নিচের সঠিক Project ও App ID-এর অধীনে Manage debug tokens-এ টোকেনটি Value ঘরে পেস্ট করে Save করুন (Name ঘরে নয়)।",
                        "In Firebase Console → App Check → Apps, select this exact App ID below, open Manage debug tokens, paste the UUID in the Value field, and click Save.",
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                if (diagInfo != null) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = "Project: ${diagInfo.projectId}",
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "Package: ${diagInfo.packageName}",
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = "App ID: ${diagInfo.mobileSdkAppId}",
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                                color = MaterialTheme.colorScheme.secondary,
                            )
                        }
                    }
                }

                if (currentToken.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(start = 12.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = tr(lang, "বর্তমান ডিভাইস টোকেন", "Current device token"),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.secondary,
                                )
                                Text(
                                    text = currentToken,
                                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            IconButton(
                                onClick = {
                                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                    cm?.setPrimaryClip(ClipData.newPlainText("App Check Debug Token", currentToken))
                                    Toast.makeText(
                                        context,
                                        tr(lang, "ডিবাগ টোকেন কপি হয়েছে", "Debug token copied"),
                                        Toast.LENGTH_SHORT,
                                    ).show()
                                },
                                modifier = Modifier.testTag("copy_app_check_token_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.ContentCopy,
                                    contentDescription = tr(lang, "কপি করুন", "Copy token"),
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = inputToken,
                    onValueChange = {
                        inputToken = it
                        testResultOk = null
                        testResultMessage = null
                    },
                    isError = !hasValidUuid,
                    label = { Text(tr(lang, "নিবন্ধিত ডিবাগ টোকেন (UUID)", "Registered debug token (UUID)")) },
                    placeholder = { Text("xxxxxxxx-xxxx-xxxx-xxxx-xxxxxxxxxxxx") },
                    supportingText = if (!hasValidUuid) {
                        {
                            Text(
                                text = tr(
                                    lang,
                                    "সঠিক UUID ফরম্যাট দিন (যেমন: 12345678-1234-1234-1234-123456789abc)",
                                    "Use a valid UUID format (e.g. 12345678-1234-1234-1234-123456789abc)",
                                ),
                                color = MaterialTheme.colorScheme.error,
                            )
                        }
                    } else null,
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("app_check_token_input"),
                )

                OutlinedButton(
                    onClick = {
                        isTesting = true
                        testResultOk = null
                        testResultMessage = null
                        testAppCheckToken(context) { result ->
                            isTesting = false
                            result.onSuccess { preview ->
                                testResultOk = true
                                testResultMessage = tr(
                                    lang,
                                    "সফল! Firebase এই টোকেন গ্রহণ করেছে ($preview...)",
                                    "Success! Firebase accepted this token ($preview...)",
                                )
                            }.onFailure { err ->
                                testResultOk = false
                                val detail = err.message ?: err.javaClass.simpleName
                                testResultMessage = tr(
                                    lang,
                                    "ব্যর্থ: $detail",
                                    "Failed: $detail",
                                )
                            }
                        }
                    },
                    enabled = !isTesting,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("test_app_check_token_button"),
                ) {
                    if (isTesting) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(tr(lang, "যাচাই হচ্ছে...", "Testing..."))
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(tr(lang, "টোকেন টেস্ট করুন", "Test Token Now"))
                    }
                }

                if (testResultMessage != null && testResultOk != null) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (testResultOk == true) {
                            MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f)
                        } else {
                            MaterialTheme.colorScheme.errorContainer
                        },
                        border = BorderStroke(
                            1.dp,
                            if (testResultOk == true) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.error.copy(alpha = 0.5f),
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = testResultMessage.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = if (testResultOk == true) {
                                MaterialTheme.colorScheme.onSecondaryContainer
                            } else {
                                MaterialTheme.colorScheme.onErrorContainer
                            },
                            modifier = Modifier.padding(12.dp),
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val ok = saveAppCheckDebugToken(context, inputToken)
                    if (ok) {
                        Toast.makeText(
                            context,
                            tr(lang, "টোকেন সেভ হয়েছে—অ্যাপ রিস্টার্ট হচ্ছে...", "Token saved — restarting app..."),
                            Toast.LENGTH_SHORT,
                        ).show()
                        restartAppProcess(context)
                    } else {
                        Toast.makeText(
                            context,
                            tr(lang, "সঠিক টোকেন লিখুন", "Enter a valid token"),
                            Toast.LENGTH_SHORT,
                        ).show()
                    }
                },
                enabled = trimmedInput.isNotEmpty() && hasValidUuid,
                modifier = Modifier.testTag("save_app_check_token_button"),
            ) {
                Text(tr(lang, "সেভ ও রিস্টার্ট", "Save & Restart"))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(tr(lang, "বন্ধ করুন", "Close"))
            }
        },
    )
}

