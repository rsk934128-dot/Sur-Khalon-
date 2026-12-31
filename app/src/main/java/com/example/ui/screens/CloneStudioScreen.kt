package com.example.ui.screens

import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.Mood
import androidx.compose.material.icons.outlined.RecordVoiceOver
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Spellcheck
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.audio.MasteringOptions
import com.example.data.audio.MasteringPreset
import com.example.data.audio.PlaybackState
import com.example.data.local.GeneratedClipEntity
import com.example.data.local.PronunciationRuleEntity
import com.example.data.local.ScriptDraftEntity
import com.example.data.local.VoiceProfileEntity
import com.example.ui.AppLanguage
import com.example.ui.INLINE_EMOTION_TAGS
import com.example.ui.PacePreset
import com.example.ui.SCRIPT_TEMPLATES
import com.example.ui.ScriptTemplate
import com.example.ui.SynthesisUiState
import com.example.ui.TonePreset
import com.example.ui.VOICE_PACE_PRESETS
import com.example.ui.VOICE_TONE_PRESETS
import com.example.ui.components.AnimatedGeneratingBars
import com.example.ui.components.BackgroundMusicMixerCard
import com.example.ui.components.MasteringEffectsCard
import com.example.ui.components.SynthesizedClipPlayerCard
import com.example.ui.components.VoiceAvatarBadge
import com.example.ui.components.VoiceComparisonCard
import com.example.ui.components.voiceAccentColor
import com.example.ui.estimateSpeechStats
import com.example.ui.splitTextIntoChapters
import com.example.ui.tr

@Composable
fun CloneStudioScreen(
    lang: AppLanguage,
    activeVoice: VoiceProfileEntity?,
    profiles: List<VoiceProfileEntity>,
    scriptDrafts: List<ScriptDraftEntity>,
    pronunciationRules: List<PronunciationRuleEntity>,
    chapterProgress: Pair<Int, Int>?,
    scriptText: String,
    selectedLanguageCode: String,
    selectedTone: TonePreset,
    selectedPace: PacePreset,
    musicTrackId: String,
    musicVolume: Float,
    masteringOptions: MasteringOptions,
    synthesisState: SynthesisUiState,
    playbackState: PlaybackState,
    darkTheme: Boolean,
    isAiScriptWorking: Boolean,
    onToggleLanguage: () -> Unit,
    onToggleTheme: () -> Unit,
    onOpenAddVoice: () -> Unit,
    onSelectVoice: (VoiceProfileEntity) -> Unit,
    onNavigateToVoices: () -> Unit,
    onScriptChange: (String) -> Unit,
    onAppendDictatedText: (String) -> Unit,
    onSaveDraft: (String) -> Unit,
    onLoadDraft: (ScriptDraftEntity) -> Unit,
    onDeleteDraft: (ScriptDraftEntity) -> Unit,
    onWriteScriptWithAi: (String) -> Unit,
    onTranslateScript: () -> Unit,
    onEnhanceEmotions: () -> Unit,
    onPolishScript: (String) -> Unit,
    onAddPronunciationRule: (String, String) -> Unit,
    onDeletePronunciationRule: (PronunciationRuleEntity) -> Unit,
    onGenerateLongStory: (String, String) -> Unit,
    onAppendEmotionTag: (String) -> Unit,
    onApplyTemplate: (ScriptTemplate) -> Unit,
    onSelectLanguage: (String) -> Unit,
    onSelectTone: (TonePreset) -> Unit,
    onSelectPace: (PacePreset) -> Unit,
    onSelectMusicTrack: (String) -> Unit,
    onMusicVolumeChange: (Float) -> Unit,
    onPreviewMusicTrack: (String) -> Unit,
    onSelectMasteringPreset: (MasteringPreset) -> Unit,
    onToggleAutoTrim: () -> Unit,
    onToggleFade: () -> Unit,
    onToggleSmartDucking: () -> Unit,
    onGenerateClick: () -> Unit,
    onTogglePlayClip: (GeneratedClipEntity) -> Unit,
    onPlayOriginalSample: (String, String) -> Unit,
    onSeekClip: (String, Float) -> Unit,
    onSkipClipBy: (String, Long) -> Unit,
    onToggleLoop: () -> Unit,
    onCyclePlaybackSpeed: () -> Unit,
    onSaveToDownloads: (GeneratedClipEntity) -> Unit,
    onToggleFavorite: (GeneratedClipEntity) -> Unit,
    onShareClip: (GeneratedClipEntity) -> Unit,
    onCopyScript: (String) -> Unit,
    onDictationUnavailable: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_studio_hero)
    } else {
        null
    }
    var showAiWriterDialog by remember { mutableStateOf(false) }
    var aiTopic by remember { mutableStateOf("") }
    var showSaveDraftDialog by remember { mutableStateOf(false) }
    var draftTitle by remember { mutableStateOf("") }
    var showDraftsDialog by remember { mutableStateOf(false) }
    var showPolishDialog by remember { mutableStateOf(false) }
    var showPronunciationDialog by remember { mutableStateOf(false) }
    var ruleFind by remember { mutableStateOf("") }
    var ruleReplace by remember { mutableStateOf("") }
    var showChaptersDialog by remember { mutableStateOf(false) }
    var storyTitle by remember { mutableStateOf("") }
    var storyRawText by remember { mutableStateOf("") }
    val speechEstimate = remember(scriptText, selectedLanguageCode) {
        estimateSpeechStats(scriptText, selectedLanguageCode)
    }

    val dictationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val matches = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            val spoken = matches?.firstOrNull()
            if (!spoken.isNullOrBlank()) {
                onAppendDictatedText(spoken)
            }
        }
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
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Hero Banner with Language & Theme toggles
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(26.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                tonalElevation = 4.dp,
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                ) {
                    AsyncImage(
                        model = R.drawable.img_studio_hero,
                        contentDescription = stringResource(R.string.cd_studio_hero),
                        placeholder = previewPainter,
                        error = previewPainter,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(Color(0xEE0D1014), Color(0xBB0D1014), Color(0x330D1014))
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Surface(
                                shape = RoundedCornerShape(99.dp),
                                color = Color(0xCC1A2029),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.GraphicEq,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(14.dp),
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = tr(lang, "AI ভয়েস ক্লোন স্টুডিও", "AI Voice Clone Studio"),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color(0xFFF4F1EA),
                                    )
                                }
                            }
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Surface(
                                    onClick = onToggleLanguage,
                                    shape = RoundedCornerShape(99.dp),
                                    color = Color(0xAA1A2029),
                                    border = BorderStroke(1.dp, Color(0x55FFFFFF)),
                                    modifier = Modifier.testTag("toggle_app_language_button"),
                                ) {
                                    Text(
                                        text = if (lang == AppLanguage.BN) "বাং/EN" else "EN/বাং",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFFF4F1EA),
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                                    )
                                }
                                IconButton(
                                    onClick = onToggleTheme,
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(Color(0x991A2029))
                                        .testTag("toggle_theme_button"),
                                ) {
                                    Icon(
                                        imageVector = if (darkTheme) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                                        contentDescription = stringResource(R.string.cd_toggle_theme),
                                        tint = Color(0xFFF4F1EA),
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            }
                        }

                        Column(modifier = Modifier.fillMaxWidth(0.78f)) {
                            Text(
                                text = tr(lang, "যেকোনো কথাকে দিন\nএকই কণ্ঠের প্রাণ", "Bring any script\nto life in one voice"),
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color(0xFFF4F1EA),
                                fontWeight = FontWeight.Bold,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = tr(
                                    lang,
                                    "আবেগ ট্যাগ ও ব্যাকগ্রাউন্ড মিউজিকসহ বাংলা ও ইংরেজি স্পিচ তৈরি করুন।",
                                    "Synthesize expressive speech with emotion tags and ambient music.",
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFD1D7E0),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }

            // Active Voice Selector Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.RecordVoiceOver, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(tr(lang, "নির্বাচিত কণ্ঠ", "Active Voice"), style = MaterialTheme.typography.titleSmall)
                        }
                        TextButton(onClick = onOpenAddVoice, modifier = Modifier.testTag("studio_add_voice_button")) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(tr(lang, "নতুন ক্লোন", "New Clone"))
                        }
                    }

                    if (activeVoice != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(onClick = onNavigateToVoices),
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        ) {
                            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                VoiceAvatarBadge(accentColorIndex = activeVoice.accentColorIndex, sizeDp = 46)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = activeVoice.name,
                                            style = MaterialTheme.typography.titleMedium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Surface(
                                            shape = RoundedCornerShape(99.dp),
                                            color = if (activeVoice.isPreset) MaterialTheme.colorScheme.surfaceContainerHighest else MaterialTheme.colorScheme.primaryContainer,
                                        ) {
                                            Text(
                                                text = if (activeVoice.isPreset) tr(lang, "স্টুডিও", "Preset") else tr(lang, "ক্লোনড", "Cloned"),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (activeVoice.isPreset) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onPrimaryContainer,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "${activeVoice.baseVoiceName} · ${activeVoice.estimatedPitchHz} Hz · ${tr(lang, "পিচ", "Pitch")} ${if (activeVoice.pitchOffsetSemitones > 0) "+" else ""}${activeVoice.pitchOffsetSemitones}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                Icon(Icons.Rounded.ArrowForward, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                            }
                        }
                    }

                    if (profiles.size > 1) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            profiles.forEach { voice ->
                                FilterChip(
                                    selected = activeVoice?.id == voice.id,
                                    onClick = { onSelectVoice(voice) },
                                    label = { Text(voice.name.substringBefore(" ·"), maxLines = 1) },
                                    leadingIcon = {
                                        if (voice.isPinned) {
                                            Icon(
                                                imageVector = Icons.Rounded.PushPin,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(14.dp),
                                            )
                                        } else {
                                            Box(
                                                modifier = Modifier
                                                    .size(8.dp)
                                                    .clip(CircleShape)
                                                    .background(voiceAccentColor(voice.accentColorIndex))
                                            )
                                        }
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    ),
                                    modifier = Modifier.testTag("quick_voice_chip_${voice.id}"),
                                )
                            }
                        }
                    }
                }
            }

            // Script Input Card + Inline Emotion Tags
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(tr(lang, "আপনার কথা লিখুন", "Your Script"), style = MaterialTheme.typography.titleSmall)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("bn-BD" to "বাংলা", "en-US" to "EN").forEach { (code, label) ->
                                val selected = selectedLanguageCode == code
                                Surface(
                                    onClick = { onSelectLanguage(code) },
                                    shape = RoundedCornerShape(99.dp),
                                    color = if (selected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                                    modifier = Modifier.testTag("lang_chip_$code"),
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (selected) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = scriptText,
                        onValueChange = onScriptChange,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(136.dp)
                            .testTag("script_text_input"),
                        placeholder = {
                            Text(
                                text = tr(lang, "এখানে বাংলা বা ইংরেজিতে যেকোনো বাক্য লিখুন...", "Type any Bengali or English script here..."),
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                            )
                        },
                        trailingIcon = {
                            if (scriptText.isNotEmpty()) {
                                IconButton(onClick = { onScriptChange("") }, modifier = Modifier.testTag("clear_script_button")) {
                                    Icon(Icons.Rounded.Clear, contentDescription = tr(lang, "মুছুন", "Clear"), modifier = Modifier.size(18.dp))
                                }
                            }
                        },
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        ),
                    )

                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Outlined.Schedule, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(15.dp))
                            Text(
                                text = tr(lang, "আনুমানিক সময়: ${speechEstimate.formattedDuration}", "Est. ${speechEstimate.formattedDuration}"),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary,
                            )
                        }
                        Text(
                            text = tr(lang, "${speechEstimate.wordCount} শব্দ · ${scriptText.length} অক্ষর", "${speechEstimate.wordCount} words · ${scriptText.length} chars"),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // AI Script Tools row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        OutlinedButton(
                            onClick = { showAiWriterDialog = true },
                            enabled = !isAiScriptWorking,
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("ai_write_script_button"),
                        ) {
                            if (isAiScriptWorking) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                )
                            } else {
                                Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(tr(lang, "AI স্ক্রিপ্ট", "AI Write"), style = MaterialTheme.typography.labelMedium)
                        }
                        OutlinedButton(
                            onClick = onTranslateScript,
                            enabled = !isAiScriptWorking && scriptText.isNotBlank(),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("ai_translate_script_button"),
                        ) {
                            Icon(Icons.Outlined.Translate, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (selectedLanguageCode.startsWith("en")) {
                                    tr(lang, "বাংলায় অনুবাদ", "To Bengali")
                                } else {
                                    tr(lang, "ইংরেজিতে অনুবাদ", "To English")
                                },
                                style = MaterialTheme.typography.labelMedium,
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, selectedLanguageCode)
                                    putExtra(RecognizerIntent.EXTRA_PROMPT, tr(lang, "এখন কথা বলুন...", "Speak your script..."))
                                }
                                runCatching { dictationLauncher.launch(intent) }
                                    .onFailure { onDictationUnavailable() }
                            },
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("dictate_script_button"),
                        ) {
                            Icon(Icons.Outlined.Mic, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(tr(lang, "বলে লিখুন", "Dictate"), style = MaterialTheme.typography.labelMedium)
                        }
                        OutlinedButton(
                            onClick = {
                                draftTitle = ""
                                showSaveDraftDialog = true
                            },
                            enabled = scriptText.isNotBlank(),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("save_draft_button"),
                        ) {
                            Icon(Icons.Outlined.BookmarkAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(tr(lang, "ড্রাফট সেভ", "Save Draft"), style = MaterialTheme.typography.labelMedium)
                        }
                        OutlinedButton(
                            onClick = { showDraftsDialog = true },
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("open_drafts_button"),
                        ) {
                            Icon(Icons.Outlined.Bookmarks, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(tr(lang, "ড্রাফট (${scriptDrafts.size})", "Drafts (${scriptDrafts.size})"), style = MaterialTheme.typography.labelMedium)
                        }
                        OutlinedButton(
                            onClick = onEnhanceEmotions,
                            enabled = !isAiScriptWorking && scriptText.isNotBlank(),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("ai_enhance_emotions_button"),
                        ) {
                            Icon(Icons.Outlined.Mood, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(tr(lang, "আবেগ যোগ করুন", "Add Emotions"), style = MaterialTheme.typography.labelMedium)
                        }
                        OutlinedButton(
                            onClick = { showPolishDialog = true },
                            enabled = !isAiScriptWorking && scriptText.isNotBlank(),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("ai_polish_script_button"),
                        ) {
                            Icon(Icons.Rounded.AutoFixHigh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(tr(lang, "AI পলিশ", "Polish"), style = MaterialTheme.typography.labelMedium)
                        }
                        OutlinedButton(
                            onClick = { showPronunciationDialog = true },
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("open_pronunciation_button"),
                        ) {
                            Icon(Icons.Outlined.Spellcheck, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(tr(lang, "উচ্চারণ (${pronunciationRules.size})", "Pronounce (${pronunciationRules.size})"), style = MaterialTheme.typography.labelMedium)
                        }
                        OutlinedButton(
                            onClick = {
                                if (storyRawText.isBlank()) storyRawText = scriptText
                                showChaptersDialog = true
                            },
                            enabled = chapterProgress == null,
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("open_chapters_generator_button"),
                        ) {
                            Icon(Icons.Outlined.MenuBook, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(tr(lang, "অধ্যায়/গল্প", "Chapters"), style = MaterialTheme.typography.labelMedium)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = tr(lang, "আবেগ ট্যাগ যোগ করুন:", "Insert emotion cue:"),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        INLINE_EMOTION_TAGS.forEach { tag ->
                            Surface(
                                onClick = { onAppendEmotionTag(tag.tag) },
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)),
                                modifier = Modifier.testTag("emotion_tag_${tag.labelEn.lowercase()}"),
                            ) {
                                Text(
                                    text = "+ ${tr(lang, tag.labelBn, tag.labelEn)}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        SCRIPT_TEMPLATES.forEach { template ->
                            Surface(
                                onClick = { onApplyTemplate(template) },
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            ) {
                                Text(
                                    text = tr(lang, template.labelBn, template.labelEn),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                )
                            }
                        }
                    }
                }
            }

            // Tone & Pace Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Tune, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(tr(lang, "আবেগ ও ধরন", "Tone & Emotion"), style = MaterialTheme.typography.titleSmall)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        VOICE_TONE_PRESETS.forEach { tone ->
                            FilterChip(
                                selected = selectedTone.id == tone.id,
                                onClick = { onSelectTone(tone) },
                                label = { Text(tr(lang, tone.labelBn, tone.labelEn)) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                ),
                                modifier = Modifier.testTag("tone_chip_${tone.id}"),
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Speed, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(tr(lang, "কথার গতি", "Speaking Pace"), style = MaterialTheme.typography.titleSmall)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        VOICE_PACE_PRESETS.forEach { pace ->
                            val selected = selectedPace.id == pace.id
                            Surface(
                                onClick = { onSelectPace(pace) },
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                                border = BorderStroke(1.dp, if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("pace_chip_${pace.id}"),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = tr(lang, pace.labelBn, pace.labelEn),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Ambient Music Mixer Card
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

            // Primary Synthesize Action Button
            val isGenerating = synthesisState is SynthesisUiState.Generating
            Button(
                onClick = onGenerateClick,
                enabled = !isGenerating && scriptText.isNotBlank() && activeVoice != null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp)
                    .testTag("generate_voice_button"),
                shape = RoundedCornerShape(18.dp),
                contentPadding = PaddingValues(horizontal = 20.dp),
            ) {
                if (isGenerating) {
                    AnimatedGeneratingBars(
                        modifier = Modifier.width(56.dp).height(24.dp),
                        barCount = 10,
                        color = MaterialTheme.colorScheme.onPrimary,
                        secondaryColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.65f),
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(tr(lang, "ভয়েস তৈরি হচ্ছে...", "Synthesizing voice..."), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                } else {
                    Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(22.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(tr(lang, "এই কণ্ঠে ভয়েস তৈরি করুন", "Generate Cloned Voice"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
            }

            if (chapterProgress != null) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f)),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        val (cur, total) = chapterProgress
                        Text(
                            text = tr(lang, "অধ্যায় তৈরি হচ্ছে: $cur / $total", "Generating story chapter $cur of $total..."),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                        LinearProgressIndicator(
                            progress = { if (total > 0) cur.toFloat() / total.toFloat() else 0f },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }

            AnimatedVisibility(
                visible = synthesisState is SynthesisUiState.Success || synthesisState is SynthesisUiState.Error,
                enter = fadeIn(),
                exit = fadeOut(),
            ) {
                when (synthesisState) {
                    is SynthesisUiState.Success -> {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = tr(lang, "তৈরিকৃত ভয়েস", "Generated Output"),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.padding(horizontal = 4.dp),
                            )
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
                            if (activeVoice != null && !activeVoice.sampleFilePath.isNullOrBlank()) {
                                VoiceComparisonCard(
                                    lang = lang,
                                    voice = activeVoice,
                                    generatedClip = synthesisState.clip,
                                    playbackState = playbackState,
                                    onPlayOriginal = {
                                        onPlayOriginalSample("compare_orig_${activeVoice.id}", activeVoice.sampleFilePath)
                                    },
                                    onPlayGenerated = { onTogglePlayClip(synthesisState.clip) },
                                )
                            }
                        }
                    }

                    is SynthesisUiState.Error -> {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.errorContainer,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
                        ) {
                            Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Outlined.ErrorOutline, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(24.dp))
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(synthesisState.message, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onErrorContainer)
                            }
                        }
                    }

                    else -> Unit
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    if (showAiWriterDialog) {
        AlertDialog(
            onDismissRequest = { showAiWriterDialog = false },
            title = {
                Text(tr(lang, "AI ভয়েসওভার স্ক্রিপ্ট লিখুন", "Write Script with AI"))
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = tr(
                            lang,
                            "কোন বিষয়ে স্ক্রিপ্ট চান লিখুন (যেমন: সকালের প্রেরণামূলক কথা, প্রযুক্তির খবর, একটি ছোট গল্প)।",
                            "Enter a topic (e.g. morning motivation, tech news update, short story intro).",
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    OutlinedTextField(
                        value = aiTopic,
                        onValueChange = { aiTopic = it },
                        placeholder = { Text(tr(lang, "বিষয় লিখুন...", "Enter topic...")) },
                        minLines = 2,
                        maxLines = 4,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ai_script_topic_input"),
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val topic = aiTopic.trim()
                        if (topic.isNotEmpty()) {
                            onWriteScriptWithAi(topic)
                            aiTopic = ""
                            showAiWriterDialog = false
                        }
                    },
                    enabled = aiTopic.isNotBlank(),
                    modifier = Modifier.testTag("confirm_ai_write_script_button"),
                ) {
                    Text(tr(lang, "লিখুন", "Generate"))
                }
            },
            dismissButton = {
                TextButton(onClick = { showAiWriterDialog = false }) {
                    Text(tr(lang, "বাতিল", "Cancel"))
                }
            },
        )
    }

    if (showSaveDraftDialog) {
        AlertDialog(
            onDismissRequest = { showSaveDraftDialog = false },
            title = { Text(tr(lang, "স্ক্রিপ্ট ড্রাফট সংরক্ষণ", "Save Script Draft")) },
            text = {
                OutlinedTextField(
                    value = draftTitle,
                    onValueChange = { draftTitle = it },
                    label = { Text(tr(lang, "ড্রাফটের নাম", "Draft Title")) },
                    placeholder = { Text(tr(lang, "যেমন: সকালের পডকাস্ট ইন্ট্রো", "e.g. Morning Podcast Intro")) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().testTag("draft_title_input"),
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSaveDraft(draftTitle)
                        showSaveDraftDialog = false
                    },
                    modifier = Modifier.testTag("confirm_save_draft_button"),
                ) {
                    Text(tr(lang, "সেভ করুন", "Save"))
                }
            },
            dismissButton = {
                TextButton(onClick = { showSaveDraftDialog = false }) {
                    Text(tr(lang, "বাতিল", "Cancel"))
                }
            },
        )
    }

    if (showDraftsDialog) {
        AlertDialog(
            onDismissRequest = { showDraftsDialog = false },
            title = { Text(tr(lang, "সংরক্ষিত স্ক্রিপ্ট ড্রাফট", "Saved Script Drafts")) },
            text = {
                if (scriptDrafts.isEmpty()) {
                    Text(
                        text = tr(lang, "এখনও কোনো ড্রাফট সংরক্ষিত নেই।", "No saved drafts yet."),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        scriptDrafts.forEach { draft ->
                            Surface(
                                onClick = {
                                    onLoadDraft(draft)
                                    showDraftsDialog = false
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
                                        Text(draft.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(draft.scriptText, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                    }
                                    IconButton(onClick = { onDeleteDraft(draft) }) {
                                        Icon(
                                            Icons.Outlined.DeleteOutline,
                                            contentDescription = tr(lang, "মুছুন", "Delete draft"),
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
                TextButton(onClick = { showDraftsDialog = false }) {
                    Text(tr(lang, "বন্ধ করুন", "Close"))
                }
            },
        )
    }

    if (showPolishDialog) {
        AlertDialog(
            onDismissRequest = { showPolishDialog = false },
            title = { Text(tr(lang, "AI স্ক্রিপ্ট পলিশ", "AI Script Polish")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = tr(lang, "আপনার স্ক্রিপ্টটি কীভাবে উন্নত করতে চান?", "Choose how to refine your script:"),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    OutlinedButton(
                        onClick = {
                            onPolishScript("shorten")
                            showPolishDialog = false
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("polish_mode_shorten"),
                    ) {
                        Text(tr(lang, "সংক্ষিপ্ত ও স্পষ্ট করুন", "Shorten & Tighten"))
                    }
                    OutlinedButton(
                        onClick = {
                            onPolishScript("punchy")
                            showPolishDialog = false
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("polish_mode_punchy"),
                    ) {
                        Text(tr(lang, "আরও আকর্ষণীয় ও প্রাণবন্ত", "Make Vivid & Engaging"))
                    }
                    OutlinedButton(
                        onClick = {
                            onPolishScript("grammar")
                            showPolishDialog = false
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("polish_mode_grammar"),
                    ) {
                        Text(tr(lang, "ব্যাকরণ ও প্রবাহ ঠিক করুন", "Fix Grammar & Flow"))
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showPolishDialog = false }) {
                    Text(tr(lang, "বন্ধ করুন", "Close"))
                }
            },
        )
    }

    if (showPronunciationDialog) {
        AlertDialog(
            onDismissRequest = { showPronunciationDialog = false },
            title = { Text(tr(lang, "কাস্টম উচ্চারণ অভিধান", "Pronunciation Dictionary")) },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = tr(
                            lang,
                            "কঠিন শব্দ বা সংক্ষিপ্তরূপের সঠিক উচ্চারণ সেট করুন। ভয়েস তৈরির সময় এগুলো স্বয়ংক্রিয়ভাবে প্রয়োগ হবে।",
                            "Map tricky words or acronyms to phonetic spellings applied automatically before speech generation.",
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    OutlinedTextField(
                        value = ruleFind,
                        onValueChange = { ruleFind = it },
                        label = { Text(tr(lang, "মূল শব্দ (যেমন: AI)", "Word (e.g. AI)")) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("pronunciation_find_input"),
                    )
                    OutlinedTextField(
                        value = ruleReplace,
                        onValueChange = { ruleReplace = it },
                        label = { Text(tr(lang, "যেভাবে বলবে (যেমন: এ আই)", "Speak as (e.g. ay-eye)")) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("pronunciation_replace_input"),
                    )
                    Button(
                        onClick = {
                            if (ruleFind.isNotBlank() && ruleReplace.isNotBlank()) {
                                onAddPronunciationRule(ruleFind, ruleReplace)
                                ruleFind = ""
                                ruleReplace = ""
                            }
                        },
                        enabled = ruleFind.isNotBlank() && ruleReplace.isNotBlank(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("add_pronunciation_rule_button"),
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(tr(lang, "নিয়ম যোগ করুন", "Add Rule"))
                    }
                    if (pronunciationRules.isNotEmpty()) {
                        pronunciationRules.forEach { rule ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        text = "${rule.findWord}  →  ${rule.replaceWith}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        modifier = Modifier.weight(1f),
                                    )
                                    IconButton(onClick = { onDeletePronunciationRule(rule) }) {
                                        Icon(
                                            Icons.Outlined.DeleteOutline,
                                            contentDescription = tr(lang, "মুছুন", "Delete rule"),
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
                TextButton(onClick = { showPronunciationDialog = false }) {
                    Text(tr(lang, "বন্ধ করুন", "Close"))
                }
            },
        )
    }

    if (showChaptersDialog) {
        val detectedChapters = remember(storyRawText) { splitTextIntoChapters(storyRawText) }
        val chapterEst = remember(storyRawText, selectedLanguageCode) { estimateSpeechStats(storyRawText, selectedLanguageCode) }
        AlertDialog(
            onDismissRequest = { showChaptersDialog = false },
            title = { Text(tr(lang, "দীর্ঘ গল্প ও অধ্যায় জেনারেটর", "Long-Form Story Generator")) },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = tr(
                            lang,
                            "প্রতিটি অনুচ্ছেদ বা --- দিয়ে ভাগ করে লিখুন। সব অধ্যায় একে একে তৈরি হয়ে একটি অডিওবুক ফাইলে জোড়া লাগবে।",
                            "Separate chapters with blank lines or --- markers. Each part generates in order and stitches into one seamless WAV.",
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    OutlinedTextField(
                        value = storyTitle,
                        onValueChange = { storyTitle = it },
                        label = { Text(tr(lang, "গল্প বা অডিওবুকের নাম", "Story / Audiobook Title")) },
                        placeholder = { Text(tr(lang, "যেমন: বর্ষার বিকেল · পর্ব ১", "e.g. Rainy Afternoon Ch.1")) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("story_title_input"),
                    )
                    OutlinedTextField(
                        value = storyRawText,
                        onValueChange = { storyRawText = it },
                        label = { Text(tr(lang, "পূর্ণ গল্প লিখুন বা পেস্ট করুন", "Paste your full story")) },
                        minLines = 5,
                        maxLines = 8,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("story_body_input"),
                    )
                    Text(
                        text = tr(
                            lang,
                            "শনাক্ত হয়েছে: ${detectedChapters.size}টি অধ্যায় · ${chapterEst.wordCount} শব্দ · ~${chapterEst.formattedDuration}",
                            "Detected: ${detectedChapters.size} chapters · ${chapterEst.wordCount} words · ~${chapterEst.formattedDuration}",
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary,
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onGenerateLongStory(storyTitle, storyRawText)
                        showChaptersDialog = false
                    },
                    enabled = detectedChapters.isNotEmpty() && activeVoice != null && chapterProgress == null,
                    modifier = Modifier.testTag("confirm_generate_chapters_button"),
                ) {
                    Text(tr(lang, "অডিওবুক তৈরি করুন", "Generate Story"))
                }
            },
            dismissButton = {
                TextButton(onClick = { showChaptersDialog = false }) {
                    Text(tr(lang, "বাতিল", "Cancel"))
                }
            },
        )
    }
}
