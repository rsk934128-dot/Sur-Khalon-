package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Podcasts
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.audio.MasteringOptions
import com.example.data.audio.MasteringPreset
import com.example.data.audio.PlaybackState
import com.example.data.local.GeneratedClipEntity
import com.example.data.local.PodcastTemplateEntity
import com.example.data.local.VoiceProfileEntity
import com.example.ui.AppLanguage
import com.example.ui.DIALOGUE_TEMPLATES
import com.example.ui.DialogueLine
import com.example.ui.DialogueTemplate
import com.example.ui.INLINE_EMOTION_TAGS
import com.example.ui.SynthesisUiState
import com.example.ui.components.AnimatedGeneratingBars
import com.example.ui.components.BackgroundMusicMixerCard
import com.example.ui.components.MasteringEffectsCard
import com.example.ui.components.SynthesizedClipPlayerCard
import com.example.ui.components.VoiceAvatarBadge
import com.example.ui.estimateSpeechStats
import com.example.ui.tr

@Composable
fun PodcastScreen(
    lang: AppLanguage,
    profiles: List<VoiceProfileEntity>,
    podcastTemplates: List<PodcastTemplateEntity>,
    hostVoice: VoiceProfileEntity?,
    guestVoice: VoiceProfileEntity?,
    dialogueLines: List<DialogueLine>,
    podcastLanguageCode: String,
    musicTrackId: String,
    musicVolume: Float,
    masteringOptions: MasteringOptions,
    synthesisState: SynthesisUiState,
    playbackState: PlaybackState,
    isGeneratingDialogueScript: Boolean,
    onSelectHostVoice: (VoiceProfileEntity) -> Unit,
    onSelectGuestVoice: (VoiceProfileEntity) -> Unit,
    onSelectLanguage: (String) -> Unit,
    onApplyTemplate: (DialogueTemplate) -> Unit,
    onSavePodcastTemplate: (String) -> Unit,
    onLoadPodcastTemplate: (PodcastTemplateEntity) -> Unit,
    onDeletePodcastTemplate: (PodcastTemplateEntity) -> Unit,
    onGenerateDialogueWithAi: (String, Int) -> Unit,
    onAddLine: (Int) -> Unit,
    onUpdateLineText: (Long, String) -> Unit,
    onToggleLineSpeaker: (Long) -> Unit,
    onMoveLineUp: (Long) -> Unit,
    onMoveLineDown: (Long) -> Unit,
    onAppendEmotionTagToLine: (Long, String) -> Unit,
    onRemoveLine: (Long) -> Unit,
    onSelectMusicTrack: (String) -> Unit,
    onMusicVolumeChange: (Float) -> Unit,
    onPreviewMusicTrack: (String) -> Unit,
    onSelectMasteringPreset: (MasteringPreset) -> Unit,
    onToggleAutoTrim: () -> Unit,
    onToggleFade: () -> Unit,
    onToggleSmartDucking: () -> Unit,
    onGeneratePodcast: () -> Unit,
    onTogglePlayClip: (GeneratedClipEntity) -> Unit,
    onSeekClip: (String, Float) -> Unit,
    onSkipClipBy: (String, Long) -> Unit,
    onToggleLoop: () -> Unit,
    onCyclePlaybackSpeed: () -> Unit,
    onSaveToDownloads: (GeneratedClipEntity) -> Unit,
    onToggleFavorite: (GeneratedClipEntity) -> Unit,
    onShareClip: (GeneratedClipEntity) -> Unit,
    onCopyScript: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showAiPodcastDialog by remember { mutableStateOf(false) }
    var aiPodcastTopic by remember { mutableStateOf("") }
    var aiTurnCount by remember { mutableIntStateOf(4) }
    var showSaveTemplateDialog by remember { mutableStateOf(false) }
    var templateTitle by remember { mutableStateOf("") }
    var showTemplatesDialog by remember { mutableStateOf(false) }
    var focusedLineId by remember { mutableStateOf<Long?>(null) }
    val targetLineId = dialogueLines.firstOrNull { it.id == focusedLineId }?.id ?: dialogueLines.lastOrNull()?.id
    val podcastEstimate = remember(dialogueLines, podcastLanguageCode) {
        val allText = dialogueLines.joinToString(" ") { it.text }
        estimateSpeechStats(allText, podcastLanguageCode)
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.tertiaryContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Podcasts,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.size(24.dp),
                    )
                }
                Column {
                    Text(
                        text = tr(lang, "পডকাস্ট ও সংলাপ স্টুডিও", "Podcast & Dialogue Studio"),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = tr(lang, "দুটি ভিন্ন কণ্ঠে প্রাণবন্ত কথোপকথন তৈরি করুন।", "Create natural two-speaker conversations."),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // Speaker 1 & Speaker 2 Selectors
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SpeakerPickerRow(
                        badgeText = tr(lang, "বক্তা ১ · হোস্ট", "Speaker 1 · Host"),
                        badgeColor = MaterialTheme.colorScheme.primary,
                        selectedVoice = hostVoice,
                        profiles = profiles,
                        onSelectVoice = onSelectHostVoice,
                    )
                    SpeakerPickerRow(
                        badgeText = tr(lang, "বক্তা ২ · অতিথি", "Speaker 2 · Guest"),
                        badgeColor = MaterialTheme.colorScheme.secondary,
                        selectedVoice = guestVoice,
                        profiles = profiles,
                        onSelectVoice = onSelectGuestVoice,
                    )
                }
            }

            // AI Podcast Script Generator Button
            OutlinedButton(
                onClick = { showAiPodcastDialog = true },
                enabled = !isGeneratingDialogueScript,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("ai_generate_podcast_script_button"),
            ) {
                if (isGeneratingDialogueScript) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(tr(lang, "AI সংলাপ তৈরি করছে...", "Writing podcast script..."))
                } else {
                    Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(tr(lang, "AI দিয়ে পডকাস্ট স্ক্রিপ্ট লিখুন", "AI Write Podcast Dialogue"))
                }
            }

            // Templates + Language toggle
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                listOf("bn-BD" to "বাংলা", "en-US" to "EN").forEach { (code, label) ->
                    FilterChip(
                        selected = podcastLanguageCode == code,
                        onClick = { onSelectLanguage(code) },
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        ),
                    )
                }
                DIALOGUE_TEMPLATES.forEach { tpl ->
                    Surface(
                        onClick = { onApplyTemplate(tpl) },
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    ) {
                        Text(
                            text = tr(lang, tpl.labelBn, tpl.labelEn),
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        )
                    }
                }
            }

            // Custom Podcast Templates row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedButton(
                    onClick = {
                        templateTitle = ""
                        showSaveTemplateDialog = true
                    },
                    enabled = dialogueLines.any { it.text.isNotBlank() },
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    modifier = Modifier.weight(1f).height(48.dp).testTag("save_podcast_template_button"),
                ) {
                    Icon(Icons.Outlined.BookmarkAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(tr(lang, "টেমপ্লেট সেভ", "Save Template"), style = MaterialTheme.typography.labelMedium)
                }
                OutlinedButton(
                    onClick = { showTemplatesDialog = true },
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    modifier = Modifier.weight(1f).height(48.dp).testTag("open_podcast_templates_button"),
                ) {
                    Icon(Icons.Outlined.Bookmarks, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(tr(lang, "আমার টেমপ্লেট (${podcastTemplates.size})", "Templates (${podcastTemplates.size})"), style = MaterialTheme.typography.labelMedium)
                }
            }

            // Dialogue Turns Editor
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    // Inline emotion chips targeting focused (or last) line
                    if (targetLineId != null) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = tr(lang, "নির্বাচিত লাইনে আবেগ যোগ করুন:", "Add emotion tag to active line:"),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary,
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                INLINE_EMOTION_TAGS.forEach { tag ->
                                    Surface(
                                        onClick = { onAppendEmotionTagToLine(targetLineId, tag.tag) },
                                        shape = RoundedCornerShape(10.dp),
                                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)),
                                        modifier = Modifier.testTag("podcast_emotion_${tag.labelEn.lowercase()}"),
                                    ) {
                                        Text(
                                            text = "+ ${tr(lang, tag.labelBn, tag.labelEn)}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }

                    dialogueLines.forEachIndexed { idx, line ->
                        val isHost = line.speakerSlot == 1
                        val isFocused = line.id == targetLineId
                        val speakerColor = if (isHost) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
                        val speakerName = (if (isHost) hostVoice?.name else guestVoice?.name)?.substringBefore(" ·")
                            ?: if (isHost) tr(lang, "হোস্ট", "Host") else tr(lang, "অতিথি", "Guest")

                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(
                                if (isFocused) 1.5.dp else 1.dp,
                                if (isFocused) speakerColor.copy(alpha = 0.75f) else speakerColor.copy(alpha = 0.35f),
                            ),
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Surface(
                                        onClick = { onToggleLineSpeaker(line.id) },
                                        shape = RoundedCornerShape(99.dp),
                                        color = speakerColor.copy(alpha = 0.16f),
                                        modifier = Modifier.testTag("toggle_speaker_line_${line.id}"),
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Text(
                                                text = "${idx + 1}. $speakerName",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = speakerColor,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Icon(Icons.Rounded.SwapHoriz, contentDescription = null, tint = speakerColor, modifier = Modifier.size(16.dp))
                                        }
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(
                                            onClick = { onMoveLineUp(line.id) },
                                            enabled = idx > 0,
                                            modifier = Modifier.testTag("move_line_up_${line.id}"),
                                        ) {
                                            Icon(
                                                Icons.Rounded.ArrowUpward,
                                                contentDescription = tr(lang, "উপরে নিন", "Move line up"),
                                                modifier = Modifier.size(18.dp),
                                            )
                                        }
                                        IconButton(
                                            onClick = { onMoveLineDown(line.id) },
                                            enabled = idx < dialogueLines.lastIndex,
                                            modifier = Modifier.testTag("move_line_down_${line.id}"),
                                        ) {
                                            Icon(
                                                Icons.Rounded.ArrowDownward,
                                                contentDescription = tr(lang, "নিচে নিন", "Move line down"),
                                                modifier = Modifier.size(18.dp),
                                            )
                                        }
                                        if (dialogueLines.size > 1) {
                                            IconButton(onClick = { onRemoveLine(line.id) }) {
                                                Icon(
                                                    Icons.Outlined.DeleteOutline,
                                                    contentDescription = tr(lang, "লাইন মুছুন", "Remove line"),
                                                    tint = MaterialTheme.colorScheme.error.copy(alpha = 0.8f),
                                                    modifier = Modifier.size(18.dp),
                                                )
                                            }
                                        }
                                    }
                                }
                                OutlinedTextField(
                                    value = line.text,
                                    onValueChange = {
                                        focusedLineId = line.id
                                        onUpdateLineText(line.id, it)
                                    },
                                    placeholder = {
                                        Text(tr(lang, "সংলাপ লিখুন... (যেমন [laughter] যোগ করতে পারেন)", "Write line... (supports [laughter], [pause])"))
                                    },
                                    minLines = 2,
                                    maxLines = 4,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .onFocusChanged { state ->
                                            if (state.isFocused) focusedLineId = line.id
                                        },
                                )
                            }
                        }
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = { onAddLine(1) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("add_host_line_button"),
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(tr(lang, "হোস্ট লাইন", "Host Line"))
                        }
                        OutlinedButton(
                            onClick = { onAddLine(2) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("add_guest_line_button"),
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(tr(lang, "অতিথি লাইন", "Guest Line"))
                        }
                    }
                }
            }

            // Music Mixer
            BackgroundMusicMixerCard(
                lang = lang,
                selectedTrackId = musicTrackId,
                volume = musicVolume,
                onSelectTrack = onSelectMusicTrack,
                onVolumeChange = onMusicVolumeChange,
                playbackState = playbackState,
                onPreviewTrack = onPreviewMusicTrack,
            )

            // Studio Mastering & Audio Effects Card
            MasteringEffectsCard(
                lang = lang,
                options = masteringOptions,
                onSelectPreset = onSelectMasteringPreset,
                onToggleAutoTrim = onToggleAutoTrim,
                onToggleFade = onToggleFade,
                onToggleSmartDucking = onToggleSmartDucking,
            )

            // Word count & estimated podcast duration
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Outlined.Schedule, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(16.dp))
                    Text(
                        text = tr(lang, "আনুমানিক সময়: ${podcastEstimate.formattedDuration}", "Est. duration: ${podcastEstimate.formattedDuration}"),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.secondary,
                    )
                }
                Text(
                    text = tr(lang, "${podcastEstimate.wordCount} শব্দ · ${dialogueLines.size} লাইন", "${podcastEstimate.wordCount} words · ${dialogueLines.size} lines"),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            // Generate Podcast Button
            val isGenerating = synthesisState is SynthesisUiState.Generating
            Button(
                onClick = onGeneratePodcast,
                enabled = !isGenerating && hostVoice != null && guestVoice != null && dialogueLines.any { it.text.isNotBlank() },
                shape = RoundedCornerShape(18.dp),
                contentPadding = PaddingValues(horizontal = 20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp)
                    .testTag("generate_podcast_button"),
            ) {
                if (isGenerating) {
                    AnimatedGeneratingBars(
                        modifier = Modifier.width(56.dp).height(24.dp),
                        barCount = 10,
                        color = MaterialTheme.colorScheme.onPrimary,
                        secondaryColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.65f),
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(tr(lang, "পডকাস্ট তৈরি হচ্ছে...", "Generating podcast..."), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                } else {
                    Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(22.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(tr(lang, "পডকাস্ট তৈরি করুন", "Generate Podcast Audio"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
            }

            AnimatedVisibility(visible = synthesisState is SynthesisUiState.Success || synthesisState is SynthesisUiState.Error) {
                when (synthesisState) {
                    is SynthesisUiState.Success -> {
                        SynthesizedClipPlayerCard(
                            clip = synthesisState.clip,
                            playbackState = playbackState,
                            lang = lang,
                            onTogglePlay = { onTogglePlayClip(synthesisState.clip) },
                            onSeek = { f -> onSeekClip("clip_${synthesisState.clip.id}", f) },
                            onShare = { onShareClip(synthesisState.clip) },
                            onCopyScript = { onCopyScript(synthesisState.clip.scriptText) },
                            onSaveToDownloads = { onSaveToDownloads(synthesisState.clip) },
                            onToggleFavorite = { onToggleFavorite(synthesisState.clip) },
                            onCycleSpeed = onCyclePlaybackSpeed,
                            onSkipBy = { delta -> onSkipClipBy("clip_${synthesisState.clip.id}", delta) },
                            onToggleLoop = onToggleLoop,
                            showWaveBackdrop = true,
                        )
                    }

                    is SynthesisUiState.Error -> {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.errorContainer,
                        ) {
                            Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Outlined.ErrorOutline, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(synthesisState.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onErrorContainer)
                            }
                        }
                    }

                    else -> Unit
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    if (showAiPodcastDialog) {
        AlertDialog(
            onDismissRequest = { showAiPodcastDialog = false },
            title = {
                Text(tr(lang, "AI পডকাস্ট সংলাপ তৈরি", "Generate Podcast Dialogue"))
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = tr(
                            lang,
                            "একটি বিষয় লিখুন—AI দুজন বক্তার জন্য স্বাভাবিক সংলাপ ও আবেগ ট্যাগ লিখে দেবে।",
                            "Enter a topic—AI will write a natural two-speaker script with emotion cues.",
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    OutlinedTextField(
                        value = aiPodcastTopic,
                        onValueChange = { aiPodcastTopic = it },
                        placeholder = { Text(tr(lang, "যেমন: ভবিষ্যতের AI ও আমাদের চাকরি", "e.g. Future of AI and creative work")) },
                        minLines = 2,
                        maxLines = 3,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ai_podcast_topic_input"),
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(4, 6).forEach { count ->
                            FilterChip(
                                selected = aiTurnCount == count,
                                onClick = { aiTurnCount = count },
                                label = {
                                    Text(tr(lang, "$count লাইন", "$count turns"))
                                },
                                modifier = Modifier.testTag("podcast_turn_count_$count"),
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val topic = aiPodcastTopic.trim()
                        if (topic.isNotEmpty()) {
                            onGenerateDialogueWithAi(topic, aiTurnCount)
                            aiPodcastTopic = ""
                            showAiPodcastDialog = false
                        }
                    },
                    enabled = aiPodcastTopic.isNotBlank(),
                    modifier = Modifier.testTag("confirm_ai_podcast_script_button"),
                ) {
                    Text(tr(lang, "তৈরি করুন", "Generate"))
                }
            },
            dismissButton = {
                TextButton(onClick = { showAiPodcastDialog = false }) {
                    Text(tr(lang, "বাতিল", "Cancel"))
                }
            },
        )
    }

    if (showSaveTemplateDialog) {
        AlertDialog(
            onDismissRequest = { showSaveTemplateDialog = false },
            title = { Text(tr(lang, "পডকাস্ট টেমপ্লেট সংরক্ষণ", "Save Podcast Template")) },
            text = {
                OutlinedTextField(
                    value = templateTitle,
                    onValueChange = { templateTitle = it },
                    label = { Text(tr(lang, "টেমপ্লেটের নাম", "Template Title")) },
                    placeholder = { Text(tr(lang, "যেমন: সাপ্তাহিক টেক আড্ডা", "e.g. Weekly Tech Chat")) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().testTag("podcast_template_title_input"),
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSavePodcastTemplate(templateTitle)
                        showSaveTemplateDialog = false
                    },
                    modifier = Modifier.testTag("confirm_save_podcast_template_button"),
                ) {
                    Text(tr(lang, "সেভ করুন", "Save"))
                }
            },
            dismissButton = {
                TextButton(onClick = { showSaveTemplateDialog = false }) {
                    Text(tr(lang, "বাতিল", "Cancel"))
                }
            },
        )
    }

    if (showTemplatesDialog) {
        AlertDialog(
            onDismissRequest = { showTemplatesDialog = false },
            title = { Text(tr(lang, "সংরক্ষিত পডকাস্ট টেমপ্লেট", "Saved Podcast Templates")) },
            text = {
                if (podcastTemplates.isEmpty()) {
                    Text(
                        text = tr(lang, "এখনও কোনো টেমপ্লেট সেভ করা হয়নি।", "No saved podcast templates yet."),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    Column(
                        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        podcastTemplates.forEach { tpl ->
                            Surface(
                                onClick = {
                                    onLoadPodcastTemplate(tpl)
                                    showTemplatesDialog = false
                                },
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(tpl.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(
                                            text = if (tpl.languageCode.startsWith("en")) "English" else "বাংলা",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    IconButton(onClick = { onDeletePodcastTemplate(tpl) }) {
                                        Icon(
                                            Icons.Outlined.DeleteOutline,
                                            contentDescription = tr(lang, "মুছুন", "Delete template"),
                                            tint = MaterialTheme.colorScheme.error.copy(alpha = 0.85f),
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showTemplatesDialog = false }) {
                    Text(tr(lang, "বন্ধ করুন", "Close"))
                }
            },
        )
    }
}

@Composable
private fun SpeakerPickerRow(
    badgeText: String,
    badgeColor: androidx.compose.ui.graphics.Color,
    selectedVoice: VoiceProfileEntity?,
    profiles: List<VoiceProfileEntity>,
    onSelectVoice: (VoiceProfileEntity) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(badgeColor))
            Spacer(modifier = Modifier.width(6.dp))
            Text(badgeText, style = MaterialTheme.typography.labelLarge, color = badgeColor)
            if (selectedVoice != null) {
                Spacer(modifier = Modifier.width(8.dp))
                Text("(${selectedVoice.baseVoiceName})", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            profiles.forEach { voice ->
                val selected = selectedVoice?.id == voice.id
                FilterChip(
                    selected = selected,
                    onClick = { onSelectVoice(voice) },
                    label = { Text(voice.name.substringBefore(" ·"), maxLines = 1) },
                    leadingIcon = {
                        VoiceAvatarBadge(accentColorIndex = voice.accentColorIndex, sizeDp = 22)
                    },
                )
            }
        }
    }
}
