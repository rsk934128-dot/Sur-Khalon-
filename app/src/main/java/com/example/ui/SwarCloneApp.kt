package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Podcasts
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.LibraryMusic
import androidx.compose.material.icons.outlined.Podcasts
import androidx.compose.material.icons.outlined.RecordVoiceOver
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.AddVoiceSheet
import com.example.ui.screens.CloneStudioScreen
import com.example.ui.screens.EditVoiceSheet
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.PodcastScreen
import com.example.ui.screens.VoicesScreen
import com.example.ui.theme.SwarCloneTheme

private data class NavDestination(
    val tab: StudioTab,
    val labelBn: String,
    val labelEn: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
)

private val NAV_DESTINATIONS = listOf(
    NavDestination(StudioTab.STUDIO, "স্টুডিও", "Studio", Icons.Filled.GraphicEq, Icons.Outlined.GraphicEq, "nav_tab_studio"),
    NavDestination(StudioTab.PODCAST, "পডকাস্ট", "Podcast", Icons.Filled.Podcasts, Icons.Outlined.Podcasts, "nav_tab_podcast"),
    NavDestination(StudioTab.VOICES, "কণ্ঠ", "Voices", Icons.Filled.RecordVoiceOver, Icons.Outlined.RecordVoiceOver, "nav_tab_voices"),
    NavDestination(StudioTab.LIBRARY, "লাইব্রেরি", "Library", Icons.Filled.LibraryMusic, Icons.Outlined.LibraryMusic, "nav_tab_library"),
)

@Composable
fun SwarCloneApp(viewModel: StudioViewModel = viewModel()) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    val lang by viewModel.appLanguage.collectAsStateWithLifecycle()
    val darkTheme by viewModel.darkTheme.collectAsStateWithLifecycle()
    val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
    val profiles by viewModel.profiles.collectAsStateWithLifecycle()
    val activeVoice by viewModel.activeVoice.collectAsStateWithLifecycle()
    val allClips by viewModel.allClips.collectAsStateWithLifecycle()
    val scriptText by viewModel.scriptText.collectAsStateWithLifecycle()
    val selectedLanguageCode by viewModel.selectedLanguageCode.collectAsStateWithLifecycle()
    val selectedTone by viewModel.selectedTone.collectAsStateWithLifecycle()
    val selectedPace by viewModel.selectedPace.collectAsStateWithLifecycle()
    val musicTrackId by viewModel.musicTrackId.collectAsStateWithLifecycle()
    val musicVolume by viewModel.musicVolume.collectAsStateWithLifecycle()
    val synthesisState by viewModel.synthesisState.collectAsStateWithLifecycle()

    // Podcast state
    val hostVoice by viewModel.hostVoice.collectAsStateWithLifecycle()
    val guestVoice by viewModel.guestVoice.collectAsStateWithLifecycle()
    val dialogueLines by viewModel.dialogueLines.collectAsStateWithLifecycle()
    val podcastLanguageCode by viewModel.podcastLanguageCode.collectAsStateWithLifecycle()
    val podcastMusicTrackId by viewModel.podcastMusicTrackId.collectAsStateWithLifecycle()
    val podcastMusicVolume by viewModel.podcastMusicVolume.collectAsStateWithLifecycle()
    val podcastSynthState by viewModel.podcastSynthState.collectAsStateWithLifecycle()

    // Sheets & Library
    val analysisState by viewModel.analysisState.collectAsStateWithLifecycle()
    val recordingState by viewModel.recordingState.collectAsStateWithLifecycle()
    val playbackState by viewModel.playbackState.collectAsStateWithLifecycle()
    val showAddVoiceSheet by viewModel.showAddVoiceSheet.collectAsStateWithLifecycle()
    val editingVoice by viewModel.editingVoice.collectAsStateWithLifecycle()
    val selectedSampleFile by viewModel.selectedSampleFile.collectAsStateWithLifecycle()
    val selectedSampleLabel by viewModel.selectedSampleLabel.collectAsStateWithLifecycle()
    val selectedSampleDurationMs by viewModel.selectedSampleDurationMs.collectAsStateWithLifecycle()
    val isAiScriptWorking by viewModel.isAiScriptWorking.collectAsStateWithLifecycle()
    val isGeneratingPodcastScript by viewModel.isGeneratingPodcastScript.collectAsStateWithLifecycle()
    val storageStats by viewModel.storageStats.collectAsStateWithLifecycle()
    val masteringOptions by viewModel.masteringOptions.collectAsStateWithLifecycle()
    val scriptDrafts by viewModel.scriptDrafts.collectAsStateWithLifecycle()
    val pronunciationRules by viewModel.pronunciationRules.collectAsStateWithLifecycle()
    val podcastTemplates by viewModel.podcastTemplates.collectAsStateWithLifecycle()
    val chapterProgress by viewModel.chapterProgress.collectAsStateWithLifecycle()
    val voicesSearchQuery by viewModel.voicesSearchQuery.collectAsStateWithLifecycle()
    val voicesSelectedTag by viewModel.voicesSelectedTag.collectAsStateWithLifecycle()
    val librarySearchQuery by viewModel.librarySearchQuery.collectAsStateWithLifecycle()
    val libraryCategory by viewModel.libraryCategory.collectAsStateWithLifecycle()
    val librarySortOption by viewModel.librarySortOption.collectAsStateWithLifecycle()
    val isPlaylistActive by viewModel.isPlaylistActive.collectAsStateWithLifecycle()
    val isLibrarySelectionMode by viewModel.isLibrarySelectionMode.collectAsStateWithLifecycle()
    val selectedClipIds by viewModel.selectedClipIds.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.snackbarEvents.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    LaunchedEffect(Unit) {
        viewModel.actionSnackbarEvents.collect { event ->
            val result = snackbarHostState.showSnackbar(
                message = event.message,
                actionLabel = event.actionLabel,
                duration = SnackbarDuration.Long,
            )
            if (result == SnackbarResult.ActionPerformed) {
                event.onAction?.invoke()
            } else {
                event.onDismissed?.invoke()
            }
        }
    }

    LaunchedEffect(currentTab) {
        if (currentTab == StudioTab.LIBRARY) {
            viewModel.refreshStorageStats()
        }
    }

    BackHandler(enabled = currentTab != StudioTab.STUDIO && !showAddVoiceSheet && editingVoice == null) {
        viewModel.selectTab(StudioTab.STUDIO)
    }

    SwarCloneTheme(darkTheme = darkTheme) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useNavRail = maxWidth >= 600.dp

            Scaffold(
                modifier = Modifier.fillMaxSize(),
                contentWindowInsets = WindowInsets.safeDrawing,
                containerColor = MaterialTheme.colorScheme.background,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                bottomBar = {
                    if (!useNavRail) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                            windowInsets = WindowInsets.navigationBars,
                        ) {
                            NAV_DESTINATIONS.forEach { dest ->
                                val selected = currentTab == dest.tab
                                val label = tr(lang, dest.labelBn, dest.labelEn)
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(dest.tab) },
                                    icon = { Icon(if (selected) dest.selectedIcon else dest.unselectedIcon, contentDescription = label) },
                                    label = { Text(label) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    ),
                                    modifier = Modifier.testTag(dest.testTag),
                                )
                            }
                        }
                    }
                },
            ) { innerPadding ->
                Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                    if (useNavRail) {
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                            modifier = Modifier.fillMaxHeight().windowInsetsPadding(WindowInsets.navigationBars),
                        ) {
                            Spacer(modifier = Modifier.weight(1f))
                            NAV_DESTINATIONS.forEach { dest ->
                                val selected = currentTab == dest.tab
                                val label = tr(lang, dest.labelBn, dest.labelEn)
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(dest.tab) },
                                    icon = { Icon(if (selected) dest.selectedIcon else dest.unselectedIcon, contentDescription = label) },
                                    label = { Text(label) },
                                    modifier = Modifier.testTag(dest.testTag),
                                )
                            }
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }

                    Crossfade(targetState = currentTab, modifier = Modifier.weight(1f), label = "tab_crossfade") { tab ->
                        when (tab) {
                            StudioTab.STUDIO -> {
                                CloneStudioScreen(
                                    lang = lang,
                                    activeVoice = activeVoice,
                                    profiles = profiles,
                                    scriptDrafts = scriptDrafts,
                                    pronunciationRules = pronunciationRules,
                                    chapterProgress = chapterProgress,
                                    scriptText = scriptText,
                                    selectedLanguageCode = selectedLanguageCode,
                                    selectedTone = selectedTone,
                                    selectedPace = selectedPace,
                                    musicTrackId = musicTrackId,
                                    musicVolume = musicVolume,
                                    masteringOptions = masteringOptions,
                                    synthesisState = synthesisState,
                                    playbackState = playbackState,
                                    darkTheme = darkTheme,
                                    isAiScriptWorking = isAiScriptWorking,
                                    onToggleLanguage = viewModel::toggleAppLanguage,
                                    onToggleTheme = viewModel::toggleTheme,
                                    onOpenAddVoice = viewModel::openAddVoiceSheet,
                                    onSelectVoice = viewModel::selectVoice,
                                    onNavigateToVoices = { viewModel.selectTab(StudioTab.VOICES) },
                                    onScriptChange = viewModel::updateScriptText,
                                    onAppendDictatedText = viewModel::appendDictatedText,
                                    onSaveDraft = viewModel::saveCurrentScriptAsDraft,
                                    onLoadDraft = viewModel::loadScriptDraft,
                                    onDeleteDraft = viewModel::deleteScriptDraft,
                                    onWriteScriptWithAi = viewModel::writeScriptWithAi,
                                    onTranslateScript = viewModel::translateCurrentScript,
                                    onEnhanceEmotions = viewModel::enhanceScriptWithEmotions,
                                    onPolishScript = viewModel::polishCurrentScript,
                                    onAddPronunciationRule = viewModel::addPronunciationRule,
                                    onDeletePronunciationRule = viewModel::deletePronunciationRule,
                                    onGenerateLongStory = viewModel::generateLongStoryChapters,
                                    onAppendEmotionTag = viewModel::appendEmotionTag,
                                    onApplyTemplate = viewModel::applyTemplate,
                                    onSelectLanguage = viewModel::selectLanguageCode,
                                    onSelectTone = viewModel::selectTone,
                                    onSelectPace = viewModel::selectPace,
                                    onSelectMusicTrack = viewModel::selectMusicTrack,
                                    onMusicVolumeChange = viewModel::updateMusicVolume,
                                    onPreviewMusicTrack = viewModel::previewMusicTrack,
                                    onSelectMasteringPreset = viewModel::selectMasteringPreset,
                                    onToggleAutoTrim = viewModel::toggleAutoTrimSilence,
                                    onToggleFade = viewModel::toggleFadeInOut,
                                    onToggleSmartDucking = viewModel::toggleSmartDucking,
                                    onGenerateClick = viewModel::synthesizeSpeech,
                                    onTogglePlayClip = viewModel::togglePlayClip,
                                    onPlayOriginalSample = viewModel::togglePlaySample,
                                    onSeekClip = viewModel::seekPlayback,
                                    onSkipClipBy = viewModel::skipPlaybackBy,
                                    onToggleLoop = viewModel::togglePlaybackLoop,
                                    onCyclePlaybackSpeed = viewModel::cyclePlaybackSpeed,
                                    onSaveToDownloads = { clip -> viewModel.saveClipToDownloads(context, clip) },
                                    onToggleFavorite = viewModel::toggleFavoriteClip,
                                    onShareClip = { clip -> viewModel.shareAudioClip(context, clip) },
                                    onCopyScript = { text -> viewModel.copyScriptToClipboard(context, text) },
                                    onDictationUnavailable = viewModel::notifyDictationUnavailable,
                                )
                            }

                            StudioTab.PODCAST -> {
                                PodcastScreen(
                                    lang = lang,
                                    profiles = profiles,
                                    podcastTemplates = podcastTemplates,
                                    hostVoice = hostVoice,
                                    guestVoice = guestVoice,
                                    dialogueLines = dialogueLines,
                                    podcastLanguageCode = podcastLanguageCode,
                                    musicTrackId = podcastMusicTrackId,
                                    musicVolume = podcastMusicVolume,
                                    masteringOptions = masteringOptions,
                                    synthesisState = podcastSynthState,
                                    playbackState = playbackState,
                                    isGeneratingDialogueScript = isGeneratingPodcastScript,
                                    onSelectHostVoice = viewModel::selectHostVoice,
                                    onSelectGuestVoice = viewModel::selectGuestVoice,
                                    onSelectLanguage = viewModel::selectPodcastLanguage,
                                    onApplyTemplate = viewModel::applyDialogueTemplate,
                                    onSavePodcastTemplate = viewModel::saveCurrentPodcastAsTemplate,
                                    onLoadPodcastTemplate = viewModel::loadPodcastTemplate,
                                    onDeletePodcastTemplate = viewModel::deletePodcastTemplate,
                                    onGenerateDialogueWithAi = viewModel::generatePodcastDialogueWithAi,
                                    onAddLine = viewModel::addDialogueLine,
                                    onUpdateLineText = viewModel::updateDialogueLineText,
                                    onToggleLineSpeaker = viewModel::toggleDialogueLineSpeaker,
                                    onMoveLineUp = viewModel::moveDialogueLineUp,
                                    onMoveLineDown = viewModel::moveDialogueLineDown,
                                    onAppendEmotionTagToLine = viewModel::appendEmotionTagToDialogueLine,
                                    onRemoveLine = viewModel::removeDialogueLine,
                                    onSelectMusicTrack = viewModel::selectPodcastMusicTrack,
                                    onMusicVolumeChange = viewModel::updatePodcastMusicVolume,
                                    onPreviewMusicTrack = viewModel::previewMusicTrack,
                                    onSelectMasteringPreset = viewModel::selectMasteringPreset,
                                    onToggleAutoTrim = viewModel::toggleAutoTrimSilence,
                                    onToggleFade = viewModel::toggleFadeInOut,
                                    onToggleSmartDucking = viewModel::toggleSmartDucking,
                                    onGeneratePodcast = viewModel::synthesizePodcast,
                                    onTogglePlayClip = viewModel::togglePlayClip,
                                    onSeekClip = viewModel::seekPlayback,
                                    onSkipClipBy = viewModel::skipPlaybackBy,
                                    onToggleLoop = viewModel::togglePlaybackLoop,
                                    onCyclePlaybackSpeed = viewModel::cyclePlaybackSpeed,
                                    onSaveToDownloads = { clip -> viewModel.saveClipToDownloads(context, clip) },
                                    onToggleFavorite = viewModel::toggleFavoriteClip,
                                    onShareClip = { clip -> viewModel.shareAudioClip(context, clip) },
                                    onCopyScript = { text -> viewModel.copyScriptToClipboard(context, text) },
                                )
                            }

                            StudioTab.VOICES -> {
                                VoicesScreen(
                                    lang = lang,
                                    profiles = profiles,
                                    activeVoiceId = activeVoice?.id,
                                    searchQuery = voicesSearchQuery,
                                    selectedTag = voicesSelectedTag,
                                    playbackState = playbackState,
                                    onSearchChange = viewModel::updateVoicesSearch,
                                    onSelectTag = viewModel::selectVoicesTag,
                                    onAddVoiceClick = viewModel::openAddVoiceSheet,
                                    onSelectVoice = { profile ->
                                        viewModel.selectVoice(profile)
                                        viewModel.selectTab(StudioTab.STUDIO)
                                    },
                                    onEditVoice = viewModel::openEditVoice,
                                    onDuplicateVoice = viewModel::duplicateVoiceProfile,
                                    onTogglePinVoice = viewModel::togglePinVoice,
                                    onPreviewSample = viewModel::togglePlaySample,
                                    onDeleteVoice = viewModel::deleteVoiceProfile,
                                )
                            }

                            StudioTab.LIBRARY -> {
                                LibraryScreen(
                                    lang = lang,
                                    clips = allClips,
                                    searchQuery = librarySearchQuery,
                                    selectedCategory = libraryCategory,
                                    sortOption = librarySortOption,
                                    isPlaylistActive = isPlaylistActive,
                                    playbackState = playbackState,
                                    storageStats = storageStats,
                                    isSelectionMode = isLibrarySelectionMode,
                                    selectedClipIds = selectedClipIds,
                                    onSearchChange = viewModel::updateLibrarySearch,
                                    onSelectCategory = viewModel::selectLibraryCategory,
                                    onSelectSortOption = viewModel::setLibrarySortOption,
                                    onTogglePlayAll = viewModel::togglePlayAllQueue,
                                    onToggleSelectionMode = viewModel::toggleLibrarySelectionMode,
                                    onToggleClipSelection = viewModel::toggleClipSelection,
                                    onSelectAllVisible = viewModel::selectAllClips,
                                    onCombineSelected = viewModel::combineSelectedClips,
                                    onShareSelected = { viewModel.shareSelectedClips(context) },
                                    onDeleteSelected = viewModel::deleteSelectedClips,
                                    onClearCache = viewModel::clearTempAudioCache,
                                    onGoToStudio = { viewModel.selectTab(StudioTab.STUDIO) },
                                    onTogglePlayClip = viewModel::togglePlayClip,
                                    onSeekClip = viewModel::seekPlayback,
                                    onSkipClipBy = viewModel::skipPlaybackBy,
                                    onToggleLoop = viewModel::togglePlaybackLoop,
                                    onCyclePlaybackSpeed = viewModel::cyclePlaybackSpeed,
                                    onRenameClip = viewModel::renameClip,
                                    onRemasterClip = viewModel::remasterClip,
                                    onSaveToDownloads = { clip -> viewModel.saveClipToDownloads(context, clip) },
                                    onToggleFavorite = viewModel::toggleFavoriteClip,
                                    onReuseInStudio = viewModel::reuseClipInStudio,
                                    onShareClip = { clip -> viewModel.shareAudioClip(context, clip) },
                                    onCopyScript = { text -> viewModel.copyScriptToClipboard(context, text) },
                                    onDeleteClip = viewModel::deleteClip,
                                )
                            }
                        }
                    }
                }
            }

            if (showAddVoiceSheet) {
                AddVoiceSheet(
                    lang = lang,
                    recordingState = recordingState,
                    selectedSampleFile = selectedSampleFile,
                    selectedSampleLabel = selectedSampleLabel,
                    selectedSampleDurationMs = selectedSampleDurationMs,
                    analysisState = analysisState,
                    playbackState = playbackState,
                    onDismiss = viewModel::closeAddVoiceSheet,
                    onStartRecording = viewModel::startRecording,
                    onStopRecording = viewModel::stopRecording,
                    onImportAudioUri = viewModel::importAudioUri,
                    onTrimSample = viewModel::trimSelectedSample,
                    onClearSample = viewModel::clearSelectedSample,
                    onPreviewSample = viewModel::togglePlaySample,
                    onAnalyzeForReview = viewModel::analyzeVoiceForReview,
                    onGeneratePreview = viewModel::generateReviewPreview,
                    onConfirmSave = viewModel::confirmSaveAnalyzedVoice,
                )
            }

            editingVoice?.let { profile ->
                EditVoiceSheet(
                    profile = profile,
                    lang = lang,
                    onDismiss = viewModel::closeEditVoice,
                    onSave = { name, baseVoice, warmth, pitchOffset, styleEn, tagsCsv ->
                        viewModel.saveEditedVoice(profile, name, baseVoice, warmth, pitchOffset, styleEn, tagsCsv)
                    },
                )
            }
        }
    }
}
