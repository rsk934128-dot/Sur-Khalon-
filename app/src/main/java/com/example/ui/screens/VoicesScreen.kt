package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.audio.PlaybackState
import com.example.data.local.VoiceProfileEntity
import com.example.ui.AppLanguage
import com.example.ui.components.VoiceAvatarBadge
import com.example.ui.tr
import kotlin.math.roundToInt

@Composable
fun VoicesScreen(
    lang: AppLanguage,
    profiles: List<VoiceProfileEntity>,
    activeVoiceId: Long?,
    searchQuery: String,
    selectedTag: String?,
    playbackState: PlaybackState,
    onSearchChange: (String) -> Unit,
    onSelectTag: (String?) -> Unit,
    onAddVoiceClick: () -> Unit,
    onSelectVoice: (VoiceProfileEntity) -> Unit,
    onEditVoice: (VoiceProfileEntity) -> Unit,
    onDuplicateVoice: (VoiceProfileEntity) -> Unit,
    onTogglePinVoice: (VoiceProfileEntity) -> Unit,
    onPreviewSample: (String, String) -> Unit,
    onDeleteVoice: (VoiceProfileEntity) -> Unit,
    modifier: Modifier = Modifier,
) {
    val allTags = remember(profiles) {
        profiles.flatMap { p -> p.tagsCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() } }
            .distinct()
    }
    val filteredProfiles = remember(profiles, searchQuery, selectedTag) {
        val q = searchQuery.trim().lowercase()
        profiles.filter { p ->
            val tags = p.tagsCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }
            val matchesTag = selectedTag == null || tags.any { it.equals(selectedTag, ignoreCase = true) }
            val matchesQuery = q.isEmpty() ||
                p.name.lowercase().contains(q) ||
                p.baseVoiceName.lowercase().contains(q) ||
                p.toneSummaryBn.lowercase().contains(q) ||
                p.tagsCsv.lowercase().contains(q)
            matchesTag && matchesQuery
        }
    }
    val customVoices = filteredProfiles.filter { !it.isPreset }
    val presetVoices = filteredProfiles.filter { it.isPreset }

    val emptyArtPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_voice_empty)
    } else {
        null
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier.widthIn(max = 640.dp).fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = tr(lang, "কণ্ঠ প্রোফাইল", "Voice Profiles"),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = tr(lang, "আপনার কণ্ঠ রেকর্ড, প্রিভিউ ও টিউন করে সংরক্ষণ করুন।", "Record, preview, tune, and save your voices."),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            item {
                Button(
                    onClick = onAddVoiceClick,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth().height(54.dp).testTag("add_new_voice_button"),
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(22.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(tr(lang, "নতুন কণ্ঠ যোগ করুন", "Add New Voice"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                }
            }

            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchChange,
                    placeholder = { Text(tr(lang, "কণ্ঠের নাম বা ট্যাগ খুঁজুন...", "Search voices or tags...")) },
                    leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchChange("") }) {
                                Icon(Icons.Rounded.Clear, contentDescription = tr(lang, "মুছুন", "Clear"))
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().testTag("voices_search_input"),
                )
            }

            if (allTags.isNotEmpty()) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        FilterChip(
                            selected = selectedTag == null,
                            onClick = { onSelectTag(null) },
                            label = { Text(tr(lang, "সব", "All")) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            ),
                        )
                        allTags.forEach { tag ->
                            FilterChip(
                                selected = selectedTag == tag,
                                onClick = { onSelectTag(tag) },
                                label = { Text(tag) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                ),
                                modifier = Modifier.testTag("voice_tag_filter_$tag"),
                            )
                        }
                    }
                }
            }

            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.38f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.3f)),
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.Top) {
                        Icon(Icons.Outlined.Info, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(18.dp).padding(top = 2.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = tr(
                                lang,
                                "দ্রষ্টব্য: আপনার নমুনা অডিওর পিচ, টোন ও ছন্দ বিশ্লেষণ করে সবচেয়ে কাছাকাছি AI স্টুডিও কণ্ঠ ও স্টাইলে স্পিচ তৈরি করা হয়।",
                                "Note: AI analyzes your sample's pitch, tone, and cadence to match the closest studio voice style.",
                            ),
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
            }

            item {
                Text(
                    text = tr(lang, "আপনার ক্লোন করা কণ্ঠ", "Your Cloned Voices"),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = 6.dp),
                )
            }

            if (customVoices.isEmpty()) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            AsyncImage(
                                model = R.drawable.img_voice_empty,
                                contentDescription = tr(lang, "খালি কণ্ঠ তালিকা", "Empty voices"),
                                placeholder = emptyArtPainter,
                                error = emptyArtPainter,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.size(132.dp).aspectRatio(1f).clip(RoundedCornerShape(24.dp)),
                            )
                            Text(tr(lang, "এখনও কোনো নিজস্ব কণ্ঠ নেই", "No custom voices yet"), style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
                            Text(
                                text = tr(
                                    lang,
                                    "১০–১৫ সেকেন্ডের পরিষ্কার অডিও রেকর্ড বা আপলোড করুন—সেভ করার আগে প্রিভিউ শুনে টিউন করতে পারবেন।",
                                    "Record or upload a 10–15s sample. You can preview and fine-tune before saving.",
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }
            } else {
                items(customVoices, key = { it.id }) { profile ->
                    VoiceProfileCard(
                        lang = lang,
                        profile = profile,
                        isSelected = profile.id == activeVoiceId,
                        playbackState = playbackState,
                        onSelect = { onSelectVoice(profile) },
                        onEdit = { onEditVoice(profile) },
                        onDuplicate = { onDuplicateVoice(profile) },
                        onTogglePin = { onTogglePinVoice(profile) },
                        onPreviewSample = { path -> onPreviewSample("voice_sample_${profile.id}", path) },
                        onDelete = { onDeleteVoice(profile) },
                    )
                }
            }

            item {
                Text(
                    text = tr(lang, "স্টুডিও প্রিসেট কণ্ঠ", "Studio Preset Voices"),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.padding(top = 10.dp),
                )
            }

            items(presetVoices, key = { it.id }) { profile ->
                VoiceProfileCard(
                    lang = lang,
                    profile = profile,
                    isSelected = profile.id == activeVoiceId,
                    playbackState = playbackState,
                    onSelect = { onSelectVoice(profile) },
                    onEdit = { onEditVoice(profile) },
                    onDuplicate = { onDuplicateVoice(profile) },
                    onTogglePin = { onTogglePinVoice(profile) },
                    onPreviewSample = null,
                    onDelete = null,
                )
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun VoiceProfileCard(
    lang: AppLanguage,
    profile: VoiceProfileEntity,
    isSelected: Boolean,
    playbackState: PlaybackState,
    onSelect: () -> Unit,
    onEdit: () -> Unit,
    onDuplicate: () -> Unit,
    onTogglePin: () -> Unit,
    onPreviewSample: ((String) -> Unit)?,
    onDelete: (() -> Unit)?,
) {
    val sampleKey = "voice_sample_${profile.id}"
    val isPlayingSample = playbackState.activeKey == sampleKey && playbackState.isPlaying
    val tags = profile.tagsCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 1.dp,
            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                VoiceAvatarBadge(accentColorIndex = profile.accentColorIndex, sizeDp = 46)
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(profile.name, style = MaterialTheme.typography.titleMedium)
                        if (profile.isPinned) {
                            Icon(
                                imageVector = Icons.Rounded.PushPin,
                                contentDescription = tr(lang, "পিন করা", "Pinned"),
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${profile.baseVoiceName} · ${profile.estimatedPitchHz} Hz · W:${(profile.warmthLevel * 100).roundToInt()}% · P:${if (profile.pitchOffsetSemitones > 0) "+" else ""}${profile.pitchOffsetSemitones}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (isSelected) {
                    Icon(Icons.Outlined.CheckCircle, contentDescription = tr(lang, "নির্বাচিত", "Selected"), tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
                }
            }

            if (tags.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    tags.forEach { tag ->
                        Surface(
                            shape = RoundedCornerShape(99.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
                        ) {
                            Text(
                                text = tag,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                    }
                }
            }

            Text(profile.toneSummaryBn, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(2.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (onPreviewSample != null && !profile.sampleFilePath.isNullOrBlank()) {
                        OutlinedButton(
                            onClick = { onPreviewSample(profile.sampleFilePath) },
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier.height(48.dp).testTag("play_sample_${profile.id}"),
                        ) {
                            Icon(if (isPlayingSample) Icons.Outlined.Pause else Icons.Outlined.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(tr(lang, "নমুনা", "Sample"))
                        }
                    }
                    IconButton(onClick = onTogglePin, modifier = Modifier.testTag("pin_voice_${profile.id}")) {
                        Icon(
                            imageVector = if (profile.isPinned) Icons.Rounded.PushPin else Icons.Outlined.PushPin,
                            contentDescription = if (profile.isPinned) tr(lang, "আনপিন করুন", "Unpin voice") else tr(lang, "উপরে পিন করুন", "Pin voice to top"),
                            tint = if (profile.isPinned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    IconButton(onClick = onEdit, modifier = Modifier.testTag("edit_voice_${profile.id}")) {
                        Icon(Icons.Outlined.Edit, contentDescription = tr(lang, "টিউনিং এডিট", "Edit tuning"), tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(20.dp))
                    }
                    IconButton(onClick = onDuplicate, modifier = Modifier.testTag("duplicate_voice_${profile.id}")) {
                        Icon(Icons.Outlined.ContentCopy, contentDescription = tr(lang, "কপি করুন", "Duplicate voice"), tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(19.dp))
                    }
                    if (onDelete != null) {
                        IconButton(onClick = onDelete, modifier = Modifier.testTag("delete_voice_${profile.id}")) {
                            Icon(Icons.Outlined.DeleteOutline, contentDescription = stringResource(R.string.cd_delete), tint = MaterialTheme.colorScheme.error.copy(alpha = 0.85f), modifier = Modifier.size(20.dp))
                        }
                    }
                }

                Button(
                    onClick = onSelect,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.primary,
                        contentColor = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onPrimary,
                    ),
                    modifier = Modifier.height(48.dp).testTag("select_voice_${profile.id}"),
                ) {
                    Text(if (isSelected) tr(lang, "নির্বাচিত", "Active") else tr(lang, "ব্যবহার করুন", "Use"), style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}
