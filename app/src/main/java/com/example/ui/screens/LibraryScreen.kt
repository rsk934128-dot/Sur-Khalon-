package com.example.ui.screens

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.CleaningServices
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.LibraryMusic
import androidx.compose.material.icons.outlined.Merge
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Sort
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.StorageStats
import com.example.data.audio.MasteringOptions
import com.example.data.audio.MasteringPreset
import com.example.data.audio.PlaybackState
import com.example.data.local.GeneratedClipEntity
import com.example.ui.AppLanguage
import com.example.ui.LibraryCategory
import com.example.ui.LibrarySortOption
import com.example.ui.components.SynthesizedClipPlayerCard
import com.example.ui.tr
import java.util.Locale

@Composable
fun LibraryScreen(
    lang: AppLanguage,
    clips: List<GeneratedClipEntity>,
    searchQuery: String,
    selectedCategory: LibraryCategory,
    sortOption: LibrarySortOption,
    isPlaylistActive: Boolean,
    playbackState: PlaybackState,
    storageStats: StorageStats,
    isSelectionMode: Boolean,
    selectedClipIds: Set<Long>,
    onSearchChange: (String) -> Unit,
    onSelectCategory: (LibraryCategory) -> Unit,
    onSelectSortOption: (LibrarySortOption) -> Unit,
    onTogglePlayAll: (List<GeneratedClipEntity>) -> Unit,
    onToggleSelectionMode: () -> Unit,
    onToggleClipSelection: (Long) -> Unit,
    onSelectAllVisible: (List<Long>) -> Unit,
    onCombineSelected: (String) -> Unit,
    onShareSelected: () -> Unit,
    onDeleteSelected: () -> Unit,
    onClearCache: () -> Unit,
    onGoToStudio: () -> Unit,
    onTogglePlayClip: (GeneratedClipEntity) -> Unit,
    onSeekClip: (String, Float) -> Unit,
    onSkipClipBy: (String, Long) -> Unit,
    onToggleLoop: () -> Unit,
    onCyclePlaybackSpeed: () -> Unit,
    onRenameClip: (GeneratedClipEntity, String) -> Unit,
    onRemasterClip: (GeneratedClipEntity, MasteringOptions) -> Unit,
    onSaveToDownloads: (GeneratedClipEntity) -> Unit,
    onToggleFavorite: (GeneratedClipEntity) -> Unit,
    onReuseInStudio: (GeneratedClipEntity) -> Unit,
    onShareClip: (GeneratedClipEntity) -> Unit,
    onCopyScript: (String) -> Unit,
    onDeleteClip: (GeneratedClipEntity) -> Unit,
    modifier: Modifier = Modifier,
) {
    var renamingClip by remember { mutableStateOf<GeneratedClipEntity?>(null) }
    var renameDraft by remember { mutableStateOf("") }
    var remasteringClip by remember { mutableStateOf<GeneratedClipEntity?>(null) }
    var remasterPreset by remember { mutableStateOf(MasteringPreset.BROADCAST) }
    var remasterTrim by remember { mutableStateOf(false) }
    var remasterFade by remember { mutableStateOf(true) }
    var showCombineDialog by remember { mutableStateOf(false) }
    var episodeTitle by remember { mutableStateOf("") }

    val visibleClips = remember(clips, searchQuery, selectedCategory, sortOption) {
        val q = searchQuery.trim().lowercase()
        clips.filter { clip ->
            val matchesCategory = when (selectedCategory) {
                LibraryCategory.ALL -> true
                LibraryCategory.FAVORITES -> clip.isFavorite
                LibraryCategory.SINGLE -> !clip.isDialogue
                LibraryCategory.PODCAST -> clip.isDialogue
            }
            val matchesQuery = q.isEmpty() ||
                clip.customTitle.lowercase().contains(q) ||
                clip.scriptText.lowercase().contains(q) ||
                clip.voiceName.lowercase().contains(q) ||
                clip.toneLabelBn.lowercase().contains(q)
            matchesCategory && matchesQuery
        }.let { filtered ->
            when (sortOption) {
                LibrarySortOption.NEWEST -> filtered.sortedByDescending { it.createdAt }
                LibrarySortOption.OLDEST -> filtered.sortedBy { it.createdAt }
                LibrarySortOption.LONGEST -> filtered.sortedByDescending { it.durationMs }
                LibrarySortOption.SHORTEST -> filtered.sortedBy { it.durationMs }
                LibrarySortOption.TITLE_AZ -> filtered.sortedBy { it.customTitle.ifBlank { it.voiceName }.lowercase() }
            }
        }
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier.widthIn(max = 640.dp).fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = tr(lang, "তৈরিকৃত লাইব্রেরি", "Saved Library"),
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = tr(lang, "খুঁজুন, নাম বদলান, জোড়া দিন বা শেয়ার করুন।", "Search, rename, combine, or share clips."),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    if (clips.isNotEmpty()) {
                        OutlinedButton(
                            onClick = onToggleSelectionMode,
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp),
                            modifier = Modifier.height(48.dp).testTag("toggle_library_select_mode"),
                        ) {
                            Icon(Icons.Outlined.Checklist, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isSelectionMode) tr(lang, "বাতিল", "Done") else tr(lang, "সিলেক্ট", "Select"))
                        }
                    }
                }
            }

            if (isSelectionMode) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = tr(lang, "${selectedClipIds.size}টি ক্লিপ নির্বাচিত", "${selectedClipIds.size} selected"),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                )
                                TextButton(
                                    onClick = { onSelectAllVisible(visibleClips.map { it.id }) },
                                ) {
                                    Text(tr(lang, "সব নির্বাচন", "Select All"))
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Button(
                                    onClick = {
                                        episodeTitle = ""
                                        showCombineDialog = true
                                    },
                                    enabled = selectedClipIds.size >= 2,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.height(48.dp).testTag("bulk_combine_clips_button"),
                                ) {
                                    Icon(Icons.Outlined.Merge, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(tr(lang, "জোড়া দিন", "Combine"))
                                }
                                OutlinedButton(
                                    onClick = onShareSelected,
                                    enabled = selectedClipIds.isNotEmpty(),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.height(48.dp).testTag("bulk_share_clips_button"),
                                ) {
                                    Icon(Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(tr(lang, "শেয়ার", "Share"))
                                }
                                OutlinedButton(
                                    onClick = onDeleteSelected,
                                    enabled = selectedClipIds.isNotEmpty(),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.height(48.dp).testTag("bulk_delete_clips_button"),
                                ) {
                                    Icon(Icons.Outlined.DeleteOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(tr(lang, "মুছুন", "Delete"))
                                }
                            }
                        }
                    }
                }
            }

            // Local Audio Storage Usage Card
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Outlined.Storage,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = tr(lang, "অডিও স্টোরেজ ব্যবহার", "Local Audio Storage"),
                                    style = MaterialTheme.typography.titleSmall,
                                )
                            }
                            Text(
                                text = formatBytes(storageStats.totalBytes),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.secondary,
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            StorageStatChip(
                                label = tr(lang, "ক্লিপ", "Clips"),
                                value = formatBytes(storageStats.generatedBytes),
                            )
                            StorageStatChip(
                                label = tr(lang, "নমুনা", "Samples"),
                                value = formatBytes(storageStats.samplesBytes),
                            )
                            StorageStatChip(
                                label = tr(lang, "ক্যাশ", "Temp"),
                                value = formatBytes(storageStats.cacheBytes),
                            )
                        }
                        OutlinedButton(
                            onClick = onClearCache,
                            enabled = storageStats.cacheBytes > 0L,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("clear_audio_cache_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.CleaningServices,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(tr(lang, "টেম্প ক্যাশ পরিষ্কার করুন", "Clear Temp Preview Cache"))
                        }
                    }
                }
            }

            if (clips.isNotEmpty()) {
                item {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = onSearchChange,
                        placeholder = { Text(tr(lang, "স্ক্রিপ্ট বা কণ্ঠের নাম খুঁজুন...", "Search script or voice name...")) },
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
                        modifier = Modifier.fillMaxWidth().testTag("library_search_input"),
                    )
                }

                item {
                    val categories = listOf(
                        LibraryCategory.ALL to tr(lang, "সব (${clips.size})", "All (${clips.size})"),
                        LibraryCategory.FAVORITES to tr(lang, "প্রিয় ★", "Favorites ★"),
                        LibraryCategory.SINGLE to tr(lang, "একক ভয়েস", "Single"),
                        LibraryCategory.PODCAST to tr(lang, "পডকাস্ট", "Podcast"),
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        categories.forEach { (cat, label) ->
                            FilterChip(
                                selected = selectedCategory == cat,
                                onClick = { onSelectCategory(cat) },
                                label = { Text(label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                ),
                                modifier = Modifier.testTag("library_cat_${cat.name.lowercase()}"),
                            )
                        }
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Button(
                            onClick = { onTogglePlayAll(visibleClips) },
                            enabled = visibleClips.isNotEmpty() || isPlaylistActive,
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp),
                            modifier = Modifier.height(48.dp).testTag("library_play_all_button"),
                        ) {
                            Icon(
                                imageVector = if (isPlaylistActive) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (isPlaylistActive) tr(lang, "থামান", "Stop All") else tr(lang, "সব চালান", "Play All"), style = MaterialTheme.typography.labelMedium)
                        }
                        Icon(
                            imageVector = Icons.Rounded.Sort,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp),
                        )
                        LibrarySortOption.entries.forEach { option ->
                            FilterChip(
                                selected = sortOption == option,
                                onClick = { onSelectSortOption(option) },
                                label = { Text(tr(lang, option.labelBn, option.labelEn)) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                ),
                                modifier = Modifier.testTag("library_sort_${option.name.lowercase()}"),
                            )
                        }
                    }
                }
            }

            if (visibleClips.isEmpty()) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Box(
                                modifier = Modifier.size(64.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(Icons.Outlined.LibraryMusic, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(30.dp))
                            }
                            Text(
                                text = if (clips.isEmpty()) tr(lang, "কোনো ক্লিপ এখনও তৈরি হয়নি", "No clips generated yet") else tr(lang, "কোনো ফলাফল পাওয়া যায়নি", "No matching clips"),
                                style = MaterialTheme.typography.titleMedium,
                                textAlign = TextAlign.Center,
                            )
                            Text(
                                text = if (clips.isEmpty()) tr(lang, "স্টুডিও বা পডকাস্ট থেকে আপনার প্রথম ক্লিপ তৈরি করুন।", "Create your first voice clip from Studio or Podcast.") else tr(lang, "অন্য কিওয়ার্ড বা ফিল্টার চেষ্টা করুন।", "Try another search term or filter."),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                            )
                            if (clips.isEmpty()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Button(onClick = onGoToStudio, shape = RoundedCornerShape(14.dp), modifier = Modifier.height(48.dp)) {
                                    Text(tr(lang, "স্টুডিওতে যান", "Go to Studio"))
                                }
                            }
                        }
                    }
                }
            } else {
                items(visibleClips, key = { it.id }) { clip ->
                    SynthesizedClipPlayerCard(
                        clip = clip,
                        playbackState = playbackState,
                        lang = lang,
                        onTogglePlay = { onTogglePlayClip(clip) },
                        onSeek = { f -> onSeekClip("clip_${clip.id}", f) },
                        onShare = { onShareClip(clip) },
                        onCopyScript = { onCopyScript(clip.scriptText) },
                        onSaveToDownloads = { onSaveToDownloads(clip) },
                        onToggleFavorite = { onToggleFavorite(clip) },
                        onReuseInStudio = { onReuseInStudio(clip) },
                        onRename = {
                            renamingClip = clip
                            renameDraft = clip.customTitle.ifBlank { clip.voiceName }
                        },
                        onRemaster = {
                            remasterPreset = MasteringPreset.fromId(clip.masteringPresetId)
                            remasterTrim = false
                            remasterFade = true
                            remasteringClip = clip
                        },
                        onCycleSpeed = onCyclePlaybackSpeed,
                        onSkipBy = { delta -> onSkipClipBy("clip_${clip.id}", delta) },
                        onToggleLoop = onToggleLoop,
                        selectionMode = isSelectionMode,
                        isSelected = clip.id in selectedClipIds,
                        onToggleSelect = { onToggleClipSelection(clip.id) },
                        onDelete = { onDeleteClip(clip) },
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }

    if (showCombineDialog) {
        AlertDialog(
            onDismissRequest = { showCombineDialog = false },
            title = { Text(tr(lang, "এপিসোড হিসেবে জোড়া দিন", "Combine Clips into Episode")) },
            text = {
                OutlinedTextField(
                    value = episodeTitle,
                    onValueChange = { episodeTitle = it },
                    label = { Text(tr(lang, "এপিসোডের নাম", "Episode Title")) },
                    placeholder = { Text(tr(lang, "যেমন: পর্ব ১ · পূর্ণ অডিও", "e.g. Episode 1 Full Mix")) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().testTag("combine_episode_title_input"),
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onCombineSelected(episodeTitle)
                        showCombineDialog = false
                    },
                    modifier = Modifier.testTag("confirm_combine_clips_button"),
                ) {
                    Text(tr(lang, "জোড়া দিন", "Combine"))
                }
            },
            dismissButton = {
                TextButton(onClick = { showCombineDialog = false }) {
                    Text(tr(lang, "বাতিল", "Cancel"))
                }
            },
        )
    }

    renamingClip?.let { clip ->
        AlertDialog(
            onDismissRequest = { renamingClip = null },
            title = { Text(tr(lang, "ক্লিপের নাম পরিবর্তন", "Rename Clip")) },
            text = {
                OutlinedTextField(
                    value = renameDraft,
                    onValueChange = { renameDraft = it },
                    label = { Text(tr(lang, "নতুন নাম", "Title")) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("rename_clip_input"),
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onRenameClip(clip, renameDraft)
                        renamingClip = null
                    },
                    enabled = renameDraft.isNotBlank(),
                    modifier = Modifier.testTag("confirm_rename_clip_button"),
                ) {
                    Text(tr(lang, "সংরক্ষণ", "Save"))
                }
            },
            dismissButton = {
                TextButton(onClick = { renamingClip = null }) {
                    Text(tr(lang, "বাতিল", "Cancel"))
                }
            },
        )
    }

    remasteringClip?.let { clip ->
        AlertDialog(
            onDismissRequest = { remasteringClip = null },
            title = { Text(tr(lang, "ক্লিপ রি-মাস্টার করুন", "Re-master Clip")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = tr(
                            lang,
                            "নতুন EQ/রিভার্ব প্রিসেট দিয়ে একটি নতুন কপি তৈরি হবে (মূল অডিও অক্ষত থাকবে)।",
                            "Creates a fresh mastered copy with your new EQ/reverb preset while keeping the original intact.",
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        MasteringPreset.entries.forEach { preset ->
                            FilterChip(
                                selected = remasterPreset == preset,
                                onClick = { remasterPreset = preset },
                                label = { Text(tr(lang, preset.labelBn, preset.labelEn)) },
                                modifier = Modifier.testTag("remaster_preset_${preset.id}"),
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        FilterChip(
                            selected = remasterTrim,
                            onClick = { remasterTrim = !remasterTrim },
                            label = { Text(tr(lang, "নীরবতা ট্রিম", "Trim Silence")) },
                        )
                        FilterChip(
                            selected = remasterFade,
                            onClick = { remasterFade = !remasterFade },
                            label = { Text(tr(lang, "ফেড ইন/আউট", "Fade In/Out")) },
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onRemasterClip(
                            clip,
                            MasteringOptions(
                                preset = remasterPreset,
                                autoTrimSilence = remasterTrim,
                                fadeInOut = remasterFade,
                                smartDucking = false,
                            ),
                        )
                        remasteringClip = null
                    },
                    modifier = Modifier.testTag("confirm_remaster_clip_button"),
                ) {
                    Text(tr(lang, "কপি তৈরি করুন", "Create Copy"))
                }
            },
            dismissButton = {
                TextButton(onClick = { remasteringClip = null }) {
                    Text(tr(lang, "বাতিল", "Cancel"))
                }
            },
        )
    }
}

@Composable
private fun StorageStatChip(label: String, value: String) {
    Column(horizontalAlignment = Alignment.Start) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

private fun formatBytes(bytes: Long): String {
    return when {
        bytes >= 1024L * 1024L -> String.format(Locale.US, "%.1f MB", bytes / (1024f * 1024f))
        bytes >= 1024L -> "${bytes / 1024L} KB"
        else -> "$bytes B"
    }
}
