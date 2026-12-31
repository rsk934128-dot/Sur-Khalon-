package com.example.ui

import android.app.Application
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import androidx.core.content.FileProvider
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.formatAiErrorMessage
import com.example.data.StorageStats
import com.example.data.VoiceRepository
import com.example.data.audio.AudioExportHelper
import com.example.data.audio.AudioPlayerManager
import com.example.data.audio.AudioRecorderManager
import com.example.data.audio.AudioTrimmer
import com.example.data.audio.MasteringOptions
import com.example.data.audio.MasteringPreset
import com.example.data.audio.PlaybackState
import com.example.data.audio.RecordingState
import com.example.data.local.GeneratedClipEntity
import com.example.data.local.PodcastTemplateEntity
import com.example.data.local.PronunciationRuleEntity
import com.example.data.local.ScriptDraftEntity
import com.example.data.local.VoiceProfileEntity
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File

private const val TAG = "StudioViewModel"
private const val PREFS_NAME = "swar_clone_prefs"
private const val KEY_APP_LANG = "app_language"
private const val KEY_DARK_THEME = "dark_theme"

data class SnackbarEvent(
    val message: String,
    val actionLabel: String? = null,
    val onAction: (() -> Unit)? = null,
    val onDismissed: (() -> Unit)? = null,
)

class StudioViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs = application.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val repository = VoiceRepository(application.applicationContext)
    private val recorderManager = AudioRecorderManager(application.applicationContext)
    private val playerManager = AudioPlayerManager()

    val profiles: StateFlow<List<VoiceProfileEntity>> = repository.profiles
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allClips: StateFlow<List<GeneratedClipEntity>> = repository.clips
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val scriptDrafts: StateFlow<List<ScriptDraftEntity>> = repository.drafts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val pronunciationRules: StateFlow<List<PronunciationRuleEntity>> = repository.pronunciationRules
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val podcastTemplates: StateFlow<List<PodcastTemplateEntity>> = repository.podcastTemplates
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recordingState: StateFlow<RecordingState> = recorderManager.state
    val playbackState: StateFlow<PlaybackState> = playerManager.state

    private val _appLanguage = MutableStateFlow(
        if (prefs.getString(KEY_APP_LANG, "BN") == "EN") AppLanguage.EN else AppLanguage.BN
    )
    val appLanguage: StateFlow<AppLanguage> = _appLanguage.asStateFlow()

    private val _darkTheme = MutableStateFlow(prefs.getBoolean(KEY_DARK_THEME, true))
    val darkTheme: StateFlow<Boolean> = _darkTheme.asStateFlow()

    private val _currentTab = MutableStateFlow(StudioTab.STUDIO)
    val currentTab: StateFlow<StudioTab> = _currentTab.asStateFlow()

    private val _selectedVoiceId = MutableStateFlow<Long?>(null)
    val activeVoice: StateFlow<VoiceProfileEntity?> = combine(profiles, _selectedVoiceId) { list, id ->
        list.firstOrNull { it.id == id } ?: list.firstOrNull { !it.isPreset } ?: list.firstOrNull()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // Podcast multi-speaker state
    private val _hostVoiceId = MutableStateFlow<Long?>(null)
    val hostVoice: StateFlow<VoiceProfileEntity?> = combine(profiles, _hostVoiceId) { list, id ->
        list.firstOrNull { it.id == id } ?: list.firstOrNull()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private val _guestVoiceId = MutableStateFlow<Long?>(null)
    val guestVoice: StateFlow<VoiceProfileEntity?> = combine(profiles, _guestVoiceId) { list, id ->
        list.firstOrNull { it.id == id } ?: list.getOrNull(1) ?: list.firstOrNull()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private var nextLineId = 4L
    private val _dialogueLines = MutableStateFlow(
        DIALOGUE_TEMPLATES.first().lines.mapIndexed { idx, (slot, text) ->
            DialogueLine(id = (idx + 1).toLong(), speakerSlot = slot, text = text)
        }
    )
    val dialogueLines: StateFlow<List<DialogueLine>> = _dialogueLines.asStateFlow()

    private val _podcastLanguageCode = MutableStateFlow("bn-BD")
    val podcastLanguageCode: StateFlow<String> = _podcastLanguageCode.asStateFlow()

    private val _podcastMusicTrackId = MutableStateFlow("warm_pad")
    val podcastMusicTrackId: StateFlow<String> = _podcastMusicTrackId.asStateFlow()

    private val _podcastMusicVolume = MutableStateFlow(0.18f)
    val podcastMusicVolume: StateFlow<Float> = _podcastMusicVolume.asStateFlow()

    private val _podcastSynthState = MutableStateFlow<SynthesisUiState>(SynthesisUiState.Idle)
    val podcastSynthState: StateFlow<SynthesisUiState> = _podcastSynthState.asStateFlow()

    // Studio state
    private val _scriptText = MutableStateFlow(SCRIPT_TEMPLATES.first().text)
    val scriptText: StateFlow<String> = _scriptText.asStateFlow()

    private val _selectedLanguageCode = MutableStateFlow("bn-BD")
    val selectedLanguageCode: StateFlow<String> = _selectedLanguageCode.asStateFlow()

    private val _selectedTone = MutableStateFlow(VOICE_TONE_PRESETS.first())
    val selectedTone: StateFlow<TonePreset> = _selectedTone.asStateFlow()

    private val _selectedPace = MutableStateFlow(VOICE_PACE_PRESETS[1])
    val selectedPace: StateFlow<PacePreset> = _selectedPace.asStateFlow()

    private val _musicTrackId = MutableStateFlow("none")
    val musicTrackId: StateFlow<String> = _musicTrackId.asStateFlow()

    private val _musicVolume = MutableStateFlow(0.16f)
    val musicVolume: StateFlow<Float> = _musicVolume.asStateFlow()

    private val _synthesisState = MutableStateFlow<SynthesisUiState>(SynthesisUiState.Idle)
    val synthesisState: StateFlow<SynthesisUiState> = _synthesisState.asStateFlow()

    // Add & Edit Voice sheets
    private val _analysisState = MutableStateFlow<VoiceAnalysisUiState>(VoiceAnalysisUiState.Idle)
    val analysisState: StateFlow<VoiceAnalysisUiState> = _analysisState.asStateFlow()

    private val _showAddVoiceSheet = MutableStateFlow(false)
    val showAddVoiceSheet: StateFlow<Boolean> = _showAddVoiceSheet.asStateFlow()

    private val _editingVoice = MutableStateFlow<VoiceProfileEntity?>(null)
    val editingVoice: StateFlow<VoiceProfileEntity?> = _editingVoice.asStateFlow()

    private val _selectedSampleFile = MutableStateFlow<File?>(null)
    val selectedSampleFile: StateFlow<File?> = _selectedSampleFile.asStateFlow()

    private val _selectedSampleMime = MutableStateFlow("audio/mp4")
    private val _selectedSampleLabel = MutableStateFlow<String?>(null)
    val selectedSampleLabel: StateFlow<String?> = _selectedSampleLabel.asStateFlow()

    private val _selectedSampleDurationMs = MutableStateFlow(0L)
    val selectedSampleDurationMs: StateFlow<Long> = _selectedSampleDurationMs.asStateFlow()

    private val _isAiScriptWorking = MutableStateFlow(false)
    val isAiScriptWorking: StateFlow<Boolean> = _isAiScriptWorking.asStateFlow()

    private val _isGeneratingPodcastScript = MutableStateFlow(false)
    val isGeneratingPodcastScript: StateFlow<Boolean> = _isGeneratingPodcastScript.asStateFlow()

    private val _storageStats = MutableStateFlow(StorageStats())
    val storageStats: StateFlow<StorageStats> = _storageStats.asStateFlow()

    // Studio Mastering & Sound Design options
    private val _masteringOptions = MutableStateFlow(MasteringOptions())
    val masteringOptions: StateFlow<MasteringOptions> = _masteringOptions.asStateFlow()

    // Voices search & tag filter
    private val _voicesSearchQuery = MutableStateFlow("")
    val voicesSearchQuery: StateFlow<String> = _voicesSearchQuery.asStateFlow()

    private val _voicesSelectedTag = MutableStateFlow<String?>(null)
    val voicesSelectedTag: StateFlow<String?> = _voicesSelectedTag.asStateFlow()

    // Library search, filters & bulk selection
    private val _librarySearchQuery = MutableStateFlow("")
    val librarySearchQuery: StateFlow<String> = _librarySearchQuery.asStateFlow()

    private val _libraryCategory = MutableStateFlow(LibraryCategory.ALL)
    val libraryCategory: StateFlow<LibraryCategory> = _libraryCategory.asStateFlow()

    private val _libraryFilterVoiceId = MutableStateFlow<Long?>(null)
    val libraryFilterVoiceId: StateFlow<Long?> = _libraryFilterVoiceId.asStateFlow()

    private val _isLibrarySelectionMode = MutableStateFlow(false)
    val isLibrarySelectionMode: StateFlow<Boolean> = _isLibrarySelectionMode.asStateFlow()

    private val _selectedClipIds = MutableStateFlow<Set<Long>>(emptySet())
    val selectedClipIds: StateFlow<Set<Long>> = _selectedClipIds.asStateFlow()

    private val _librarySortOption = MutableStateFlow(LibrarySortOption.NEWEST)
    val librarySortOption: StateFlow<LibrarySortOption> = _librarySortOption.asStateFlow()

    // Long-form story chapter generation state
    private val _chapterProgress = MutableStateFlow<Pair<Int, Int>?>(null)
    val chapterProgress: StateFlow<Pair<Int, Int>?> = _chapterProgress.asStateFlow()

    // Continuous playlist autoplay state
    private var playlistQueue: List<GeneratedClipEntity> = emptyList()
    private val _isPlaylistActive = MutableStateFlow(false)
    val isPlaylistActive: StateFlow<Boolean> = _isPlaylistActive.asStateFlow()

    private val _snackbarEvents = MutableSharedFlow<String>()
    val snackbarEvents: SharedFlow<String> = _snackbarEvents.asSharedFlow()

    private val _actionSnackbarEvents = MutableSharedFlow<SnackbarEvent>()
    val actionSnackbarEvents: SharedFlow<SnackbarEvent> = _actionSnackbarEvents.asSharedFlow()

    init {
        playerManager.onTrackCompleted = { finishedKey ->
            if (_isPlaylistActive.value && playlistQueue.isNotEmpty() && finishedKey.startsWith("clip_")) {
                val finishedId = finishedKey.removePrefix("clip_").toLongOrNull()
                val idx = playlistQueue.indexOfFirst { it.id == finishedId }
                if (idx >= 0 && idx + 1 < playlistQueue.size) {
                    val nextClip = playlistQueue[idx + 1]
                    playerManager.togglePlay("clip_${nextClip.id}", nextClip.audioFilePath) { err ->
                        viewModelScope.launch { _snackbarEvents.emit(err) }
                    }
                } else {
                    _isPlaylistActive.value = false
                    playlistQueue = emptyList()
                    viewModelScope.launch {
                        _snackbarEvents.emit(msg("প্লেলিস্ট শেষ হয়েছে!", "Playlist finished!"))
                    }
                }
            }
        }
        viewModelScope.launch {
            repository.ensurePresetVoicesSeeded()
            refreshStorageStats()
        }
    }

    fun refreshStorageStats() {
        viewModelScope.launch {
            _storageStats.value = repository.getStorageStats()
        }
    }

    private fun msg(bn: String, en: String): String = tr(_appLanguage.value, bn, en)

    fun toggleAppLanguage() {
        val next = if (_appLanguage.value == AppLanguage.BN) AppLanguage.EN else AppLanguage.BN
        _appLanguage.value = next
        prefs.edit().putString(KEY_APP_LANG, next.name).apply()
    }

    fun toggleTheme() {
        val next = !_darkTheme.value
        _darkTheme.value = next
        prefs.edit().putBoolean(KEY_DARK_THEME, next).apply()
    }

    fun selectTab(tab: StudioTab) {
        _currentTab.value = tab
    }

    fun selectVoice(profile: VoiceProfileEntity) {
        _selectedVoiceId.value = profile.id
        _selectedLanguageCode.value = if (profile.languageHint.startsWith("en")) "en-US" else "bn-BD"
        viewModelScope.launch {
            _snackbarEvents.emit(msg("“${profile.name}” নির্বাচন করা হয়েছে", "Selected \"${profile.name}\""))
        }
    }

    fun updateScriptText(text: String) {
        _scriptText.value = text
    }

    fun appendEmotionTag(tag: String) {
        val current = _scriptText.value
        val spacer = if (current.isBlank() || current.endsWith(" ")) "" else " "
        _scriptText.value = "$current$spacer$tag "
    }

    fun applyTemplate(template: ScriptTemplate) {
        _scriptText.value = template.text
        _selectedLanguageCode.value = template.languageCode
    }

    fun selectLanguageCode(code: String) {
        _selectedLanguageCode.value = code
    }

    fun selectTone(tone: TonePreset) {
        _selectedTone.value = tone
    }

    fun selectPace(pace: PacePreset) {
        _selectedPace.value = pace
    }

    fun selectMusicTrack(trackId: String) {
        _musicTrackId.value = trackId
    }

    fun updateMusicVolume(volume: Float) {
        _musicVolume.value = volume.coerceIn(0.05f, 0.45f)
    }

    fun selectMasteringPreset(preset: MasteringPreset) {
        _masteringOptions.value = _masteringOptions.value.copy(preset = preset)
    }

    fun toggleAutoTrimSilence() {
        _masteringOptions.value = _masteringOptions.value.copy(autoTrimSilence = !_masteringOptions.value.autoTrimSilence)
    }

    fun toggleFadeInOut() {
        _masteringOptions.value = _masteringOptions.value.copy(fadeInOut = !_masteringOptions.value.fadeInOut)
    }

    fun toggleSmartDucking() {
        _masteringOptions.value = _masteringOptions.value.copy(smartDucking = !_masteringOptions.value.smartDucking)
    }

    fun appendDictatedText(spoken: String) {
        val clean = spoken.trim()
        if (clean.isEmpty()) return
        val current = _scriptText.value.trimEnd()
        _scriptText.value = if (current.isBlank()) clean else "$current $clean"
        viewModelScope.launch {
            _snackbarEvents.emit(msg("ভয়েস টেক্সট যোগ করা হয়েছে!", "Dictated text added!"))
        }
    }

    fun notifyDictationUnavailable() {
        viewModelScope.launch {
            _snackbarEvents.emit(msg("এই ডিভাইসে ভয়েস ডিকটেশন সাপোর্ট করে না।", "Voice dictation is not available on this device."))
        }
    }

    fun saveCurrentScriptAsDraft(title: String) {
        val text = _scriptText.value.trim()
        if (text.isEmpty()) {
            viewModelScope.launch { _snackbarEvents.emit(msg("আগে কিছু স্ক্রিপ্ট লিখুন।", "Write a script first.")) }
            return
        }
        viewModelScope.launch {
            repository.saveScriptDraft(title, text, _selectedLanguageCode.value)
            _snackbarEvents.emit(msg("ড্রাফট সংরক্ষিত হয়েছে!", "Script draft saved!"))
        }
    }

    fun loadScriptDraft(draft: ScriptDraftEntity) {
        _scriptText.value = draft.scriptText
        _selectedLanguageCode.value = draft.languageCode
        viewModelScope.launch {
            _snackbarEvents.emit(msg("“${draft.title}” লোড করা হয়েছে", "Loaded \"${draft.title}\""))
        }
    }

    fun deleteScriptDraft(draft: ScriptDraftEntity) {
        viewModelScope.launch {
            repository.deleteScriptDraft(draft)
            _snackbarEvents.emit(msg("ড্রাফট মুছে ফেলা হয়েছে", "Draft deleted"))
        }
    }

    fun previewMusicTrack(trackId: String) {
        if (trackId == "none") {
            playerManager.stop()
            return
        }
        viewModelScope.launch {
            runCatching {
                val previewFile = repository.getOrCreateMusicPreviewFile(trackId)
                playerManager.togglePlay("music_preview_$trackId", previewFile.absolutePath) { err ->
                    viewModelScope.launch { _snackbarEvents.emit(err) }
                }
            }.onFailure {
                _snackbarEvents.emit(msg("মিউজিক প্রিভিউ চালানো যায়নি।", "Could not preview music."))
            }
        }
    }

    fun writeScriptWithAi(topic: String) {
        val cleanTopic = topic.trim()
        if (cleanTopic.isEmpty()) return
        viewModelScope.launch {
            _isAiScriptWorking.value = true
            try {
                val generated = repository.writeScript(
                    topic = cleanTopic,
                    languageCode = _selectedLanguageCode.value,
                    toneLabel = _selectedTone.value.labelEn,
                )
                if (generated.isNotBlank()) {
                    _scriptText.value = generated
                    _snackbarEvents.emit(msg("AI স্ক্রিপ্ট তৈরি হয়েছে!", "AI script ready!"))
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI script generation failed", e)
                _snackbarEvents.emit(
                    formatAiErrorMessage(e, _appLanguage.value == AppLanguage.BN, msg("স্ক্রিপ্ট তৈরি করা যায়নি।", "Failed to write script."))
                )
            } finally {
                _isAiScriptWorking.value = false
            }
        }
    }

    fun translateCurrentScript() {
        val current = _scriptText.value.trim()
        if (current.isEmpty()) {
            viewModelScope.launch { _snackbarEvents.emit(msg("প্রথমে কিছু টেক্সট লিখুন।", "Write some text first.")) }
            return
        }
        val targetLang = if (_selectedLanguageCode.value.startsWith("en")) "bn-BD" else "en-US"
        viewModelScope.launch {
            _isAiScriptWorking.value = true
            try {
                val translated = repository.translateScript(current, targetLang)
                if (translated.isNotBlank()) {
                    _scriptText.value = translated
                    _selectedLanguageCode.value = targetLang
                    _snackbarEvents.emit(
                        if (targetLang == "en-US") msg("ইংরেজিতে অনুবাদ সম্পন্ন!", "Translated to English!")
                        else msg("বাংলায় অনুবাদ সম্পন্ন!", "Translated to Bengali!")
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Script translation failed", e)
                _snackbarEvents.emit(
                    formatAiErrorMessage(e, _appLanguage.value == AppLanguage.BN, msg("অনুবাদ করা যায়নি।", "Translation failed."))
                )
            } finally {
                _isAiScriptWorking.value = false
            }
        }
    }

    fun enhanceScriptWithEmotions() {
        val current = _scriptText.value.trim()
        if (current.isEmpty()) {
            viewModelScope.launch { _snackbarEvents.emit(msg("প্রথমে কিছু টেক্সট লিখুন।", "Write some text first.")) }
            return
        }
        viewModelScope.launch {
            _isAiScriptWorking.value = true
            try {
                val enhanced = repository.addEmotionTags(current)
                if (enhanced.isNotBlank()) {
                    _scriptText.value = enhanced
                    _snackbarEvents.emit(msg("আবেগ ট্যাগ যোগ করা হয়েছে!", "Emotion cues added!"))
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Emotion enhancement failed", e)
                _snackbarEvents.emit(
                    formatAiErrorMessage(e, _appLanguage.value == AppLanguage.BN, msg("আবেগ ট্যাগ যোগ করা যায়নি।", "Could not enhance emotions."))
                )
            } finally {
                _isAiScriptWorking.value = false
            }
        }
    }

    fun polishCurrentScript(mode: String) {
        val current = _scriptText.value.trim()
        if (current.isEmpty()) {
            viewModelScope.launch { _snackbarEvents.emit(msg("প্রথমে কিছু টেক্সট লিখুন।", "Write some text first.")) }
            return
        }
        viewModelScope.launch {
            _isAiScriptWorking.value = true
            try {
                val polished = repository.polishScript(current, mode, _selectedLanguageCode.value)
                if (polished.isNotBlank()) {
                    _scriptText.value = polished
                    val label = when (mode) {
                        "shorten" -> msg("স্ক্রিপ্ট সংক্ষিপ্ত করা হয়েছে!", "Script shortened!")
                        "punchy" -> msg("স্ক্রিপ্ট আরও আকর্ষণীয় করা হয়েছে!", "Script made punchier!")
                        else -> msg("ব্যাকরণ ও প্রবাহ ঠিক করা হয়েছে!", "Grammar polished!")
                    }
                    _snackbarEvents.emit(label)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Script polish failed", e)
                _snackbarEvents.emit(
                    formatAiErrorMessage(e, _appLanguage.value == AppLanguage.BN, msg("পলিশ করা যায়নি।", "Could not polish script."))
                )
            } finally {
                _isAiScriptWorking.value = false
            }
        }
    }

    fun addPronunciationRule(findWord: String, replaceWith: String) {
        val cleanFind = findWord.trim()
        val cleanReplace = replaceWith.trim()
        if (cleanFind.isEmpty() || cleanReplace.isEmpty()) return
        viewModelScope.launch {
            repository.savePronunciationRule(cleanFind, cleanReplace)
            _snackbarEvents.emit(msg("উচ্চারণ নিয়ম যোগ হয়েছে", "Pronunciation rule added"))
        }
    }

    fun deletePronunciationRule(rule: PronunciationRuleEntity) {
        viewModelScope.launch {
            repository.deletePronunciationRule(rule)
        }
    }

    fun togglePinVoice(profile: VoiceProfileEntity) {
        viewModelScope.launch {
            val nextPinned = !profile.isPinned
            repository.setProfilePinned(profile.id, nextPinned)
            _snackbarEvents.emit(
                if (nextPinned) msg("“${profile.name}” উপরে পিন করা হয়েছে", "Pinned \"${profile.name}\" to top")
                else msg("“${profile.name}” আনপিন করা হয়েছে", "Unpinned \"${profile.name}\"")
            )
        }
    }

    fun saveCurrentPodcastAsTemplate(title: String) {
        val valid = _dialogueLines.value.filter { it.text.isNotBlank() }
        if (valid.isEmpty()) {
            viewModelScope.launch { _snackbarEvents.emit(msg("আগে অন্তত একটি সংলাপ লিখুন।", "Add dialogue lines first.")) }
            return
        }
        viewModelScope.launch {
            repository.savePodcastTemplate(title, _podcastLanguageCode.value, valid)
            _snackbarEvents.emit(msg("পডকাস্ট টেমপ্লেট সংরক্ষিত হয়েছে!", "Podcast template saved!"))
        }
    }

    fun loadPodcastTemplate(template: PodcastTemplateEntity) {
        val turns = repository.decodePodcastTemplateTurns(template.turnsJson)
        if (turns.isEmpty()) return
        _podcastLanguageCode.value = template.languageCode
        _dialogueLines.value = turns.map { (slot, text) ->
            DialogueLine(id = nextLineId++, speakerSlot = slot, text = text)
        }
        viewModelScope.launch {
            _snackbarEvents.emit(msg("“${template.title}” লোড করা হয়েছে", "Loaded \"${template.title}\""))
        }
    }

    fun deletePodcastTemplate(template: PodcastTemplateEntity) {
        viewModelScope.launch {
            repository.deletePodcastTemplate(template)
            _snackbarEvents.emit(msg("টেমপ্লেট মুছে ফেলা হয়েছে", "Template deleted"))
        }
    }

    fun generateLongStoryChapters(title: String, rawStoryText: String) {
        val voice = activeVoice.value
        if (voice == null) {
            viewModelScope.launch { _snackbarEvents.emit(msg("একটি কণ্ঠ নির্বাচন করুন।", "Select a voice first.")) }
            return
        }
        val chapters = splitTextIntoChapters(rawStoryText)
        if (chapters.isEmpty()) {
            viewModelScope.launch { _snackbarEvents.emit(msg("গল্পের লেখা দিন।", "Enter story text first.")) }
            return
        }
        viewModelScope.launch {
            _chapterProgress.value = 0 to chapters.size
            _synthesisState.value = SynthesisUiState.Generating
            try {
                val clip = repository.synthesizeLongStoryChapters(
                    voice = voice,
                    title = title,
                    chapters = chapters,
                    toneLabelBn = _selectedTone.value.labelBn,
                    toneInstructionEn = _selectedTone.value.instructionEn,
                    paceLabelBn = _selectedPace.value.labelBn,
                    paceInstructionEn = _selectedPace.value.instructionEn,
                    languageCode = _selectedLanguageCode.value,
                    musicTrackId = _musicTrackId.value,
                    musicVolume = _musicVolume.value,
                    masteringOptions = _masteringOptions.value,
                    pronunciationRules = pronunciationRules.value,
                    onProgress = { cur, total ->
                        _chapterProgress.value = cur to total
                    },
                )
                _synthesisState.value = SynthesisUiState.Success(clip)
                refreshStorageStats()
                _snackbarEvents.emit(
                    msg("“${clip.customTitle}” (${chapters.size} অধ্যায়) তৈরি হয়েছে!", "Created \"${clip.customTitle}\" (${chapters.size} chapters)!")
                )
                playerManager.togglePlay("clip_${clip.id}", clip.audioFilePath) { err ->
                    viewModelScope.launch { _snackbarEvents.emit(err) }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Chapter generation failed", e)
                _synthesisState.value = SynthesisUiState.Error(
                    formatAiErrorMessage(e, _appLanguage.value == AppLanguage.BN, msg("অধ্যায় তৈরি করা যায়নি।", "Could not generate story chapters."))
                )
            } finally {
                _chapterProgress.value = null
            }
        }
    }

    fun remasterClip(clip: GeneratedClipEntity, options: MasteringOptions) {
        viewModelScope.launch {
            runCatching {
                val copy = repository.remasterSavedClip(clip, options)
                refreshStorageStats()
                _snackbarEvents.emit(msg("রি-মাস্টার কপি তৈরি: “${copy.customTitle}”", "Remastered copy saved: \"${copy.customTitle}\""))
                playerManager.togglePlay("clip_${copy.id}", copy.audioFilePath) { err ->
                    viewModelScope.launch { _snackbarEvents.emit(err) }
                }
            }.onFailure { err ->
                Log.e(TAG, "Remaster failed", err)
                _snackbarEvents.emit(err.localizedMessage ?: msg("রি-মাস্টার করা যায়নি।", "Could not remaster clip."))
            }
        }
    }

    fun setLibrarySortOption(option: LibrarySortOption) {
        _librarySortOption.value = option
    }

    fun togglePlayAllQueue(clips: List<GeneratedClipEntity>) {
        if (_isPlaylistActive.value) {
            _isPlaylistActive.value = false
            playlistQueue = emptyList()
            playerManager.stop()
            return
        }
        if (clips.isEmpty()) return
        playlistQueue = clips
        _isPlaylistActive.value = true
        val first = clips.first()
        if (playbackState.value.activeKey == "clip_${first.id}" && playbackState.value.isPlaying) {
            return
        }
        playerManager.togglePlay("clip_${first.id}", first.audioFilePath) { err ->
            viewModelScope.launch { _snackbarEvents.emit(err) }
        }
        viewModelScope.launch {
            _snackbarEvents.emit(msg("প্লেলিস্ট শুরু: ${clips.size}টি ক্লিপ", "Playing queue: ${clips.size} clips"))
        }
    }

    // Podcast multi-speaker controls
    fun selectHostVoice(profile: VoiceProfileEntity) {
        _hostVoiceId.value = profile.id
    }

    fun selectGuestVoice(profile: VoiceProfileEntity) {
        _guestVoiceId.value = profile.id
    }

    fun selectPodcastLanguage(code: String) {
        _podcastLanguageCode.value = code
    }

    fun selectPodcastMusicTrack(trackId: String) {
        _podcastMusicTrackId.value = trackId
    }

    fun updatePodcastMusicVolume(volume: Float) {
        _podcastMusicVolume.value = volume.coerceIn(0.05f, 0.45f)
    }

    fun applyDialogueTemplate(template: DialogueTemplate) {
        _podcastLanguageCode.value = template.languageCode
        _dialogueLines.value = template.lines.map { (slot, text) ->
            DialogueLine(id = nextLineId++, speakerSlot = slot, text = text)
        }
    }

    fun addDialogueLine(speakerSlot: Int) {
        _dialogueLines.value = _dialogueLines.value + DialogueLine(
            id = nextLineId++,
            speakerSlot = speakerSlot,
            text = "",
        )
    }

    fun updateDialogueLineText(lineId: Long, text: String) {
        _dialogueLines.value = _dialogueLines.value.map {
            if (it.id == lineId) it.copy(text = text) else it
        }
    }

    fun toggleDialogueLineSpeaker(lineId: Long) {
        _dialogueLines.value = _dialogueLines.value.map {
            if (it.id == lineId) it.copy(speakerSlot = if (it.speakerSlot == 1) 2 else 1) else it
        }
    }

    fun removeDialogueLine(lineId: Long) {
        if (_dialogueLines.value.size > 1) {
            _dialogueLines.value = _dialogueLines.value.filterNot { it.id == lineId }
        }
    }

    fun moveDialogueLineUp(lineId: Long) {
        val list = _dialogueLines.value.toMutableList()
        val idx = list.indexOfFirst { it.id == lineId }
        if (idx > 0) {
            val item = list.removeAt(idx)
            list.add(idx - 1, item)
            _dialogueLines.value = list
        }
    }

    fun moveDialogueLineDown(lineId: Long) {
        val list = _dialogueLines.value.toMutableList()
        val idx = list.indexOfFirst { it.id == lineId }
        if (idx >= 0 && idx < list.size - 1) {
            val item = list.removeAt(idx)
            list.add(idx + 1, item)
            _dialogueLines.value = list
        }
    }

    fun appendEmotionTagToDialogueLine(lineId: Long, tag: String) {
        _dialogueLines.value = _dialogueLines.value.map { line ->
            if (line.id == lineId) {
                val spacer = if (line.text.isBlank() || line.text.endsWith(" ")) "" else " "
                line.copy(text = "${line.text}$spacer$tag ")
            } else {
                line
            }
        }
    }

    fun generatePodcastDialogueWithAi(topic: String, turnCount: Int) {
        val cleanTopic = topic.trim()
        if (cleanTopic.isEmpty()) return
        val hostName = hostVoice.value?.name?.substringBefore(" ·") ?: "Host"
        val guestName = guestVoice.value?.name?.substringBefore(" ·") ?: "Guest"
        viewModelScope.launch {
            _isGeneratingPodcastScript.value = true
            try {
                val turns = repository.generatePodcastScript(
                    topic = cleanTopic,
                    hostName = hostName,
                    guestName = guestName,
                    languageCode = _podcastLanguageCode.value,
                    turnCount = turnCount,
                )
                if (turns.isNotEmpty()) {
                    _dialogueLines.value = turns.map { (slot, text) ->
                        DialogueLine(id = nextLineId++, speakerSlot = slot, text = text)
                    }
                    _snackbarEvents.emit(msg("পডকাস্ট সংলাপ তৈরি হয়েছে!", "Podcast dialogue generated!"))
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI podcast dialogue failed", e)
                _snackbarEvents.emit(
                    formatAiErrorMessage(e, _appLanguage.value == AppLanguage.BN, msg("পডকাস্ট স্ক্রিপ্ট তৈরি করা যায়নি।", "Could not generate dialogue."))
                )
            } finally {
                _isGeneratingPodcastScript.value = false
            }
        }
    }

    fun synthesizePodcast() {
        val host = hostVoice.value
        val guest = guestVoice.value
        if (host == null || guest == null) {
            _podcastSynthState.value = SynthesisUiState.Error(
                msg("দুটি কণ্ঠ নির্বাচন করুন।", "Select both speaker voices.")
            )
            return
        }
        val validLines = _dialogueLines.value.filter { it.text.isNotBlank() }
        if (validLines.isEmpty()) {
            _podcastSynthState.value = SynthesisUiState.Error(
                msg("অন্তত একটি সংলাপ লিখুন।", "Write at least one dialogue line.")
            )
            return
        }

        viewModelScope.launch {
            _podcastSynthState.value = SynthesisUiState.Generating
            try {
                val clip = repository.synthesizeAndSaveDialogue(
                    hostVoice = host,
                    guestVoice = guest,
                    lines = validLines,
                    languageCode = _podcastLanguageCode.value,
                    musicTrackId = _podcastMusicTrackId.value,
                    musicVolume = _podcastMusicVolume.value,
                    masteringOptions = _masteringOptions.value,
                    pronunciationRules = pronunciationRules.value,
                )
                _podcastSynthState.value = SynthesisUiState.Success(clip)
                refreshStorageStats()
                playerManager.togglePlay("clip_${clip.id}", clip.audioFilePath) { err ->
                    viewModelScope.launch { _snackbarEvents.emit(err) }
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Podcast synthesis timed out", e)
                _podcastSynthState.value = SynthesisUiState.Error(
                    msg("পডকাস্ট তৈরির সময় শেষ হয়েছে। ছোট সংলাপ দিয়ে চেষ্টা করুন।", "Generation timed out. Try fewer lines.")
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Podcast synthesis failed", e)
                _podcastSynthState.value = SynthesisUiState.Error(
                    formatAiErrorMessage(e, _appLanguage.value == AppLanguage.BN, msg("পডকাস্ট তৈরি করা যায়নি।", "Could not generate podcast."))
                )
            }
        }
    }

    // Voice edit sheet
    fun openEditVoice(profile: VoiceProfileEntity) {
        _editingVoice.value = profile
    }

    fun closeEditVoice() {
        _editingVoice.value = null
    }

    fun saveEditedVoice(
        profile: VoiceProfileEntity,
        newName: String,
        newBaseVoice: String,
        newWarmth: Float,
        newPitchOffset: Int,
        newStyleEn: String,
        newTagsCsv: String = profile.tagsCsv,
    ) {
        viewModelScope.launch {
            val updated = profile.copy(
                name = newName.trim().ifBlank { profile.name },
                baseVoiceName = newBaseVoice,
                warmthLevel = newWarmth.coerceIn(0f, 1f),
                pitchOffsetSemitones = newPitchOffset.coerceIn(-4, 4),
                styleInstructionEn = newStyleEn.trim().ifBlank { profile.styleInstructionEn },
                tagsCsv = newTagsCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }.distinct().joinToString(","),
            )
            repository.updateVoiceProfile(updated)
            _editingVoice.value = null
            _snackbarEvents.emit(msg("“${updated.name}” আপডেট করা হয়েছে", "Updated \"${updated.name}\""))
        }
    }

    fun updateVoicesSearch(query: String) {
        _voicesSearchQuery.value = query
    }

    fun selectVoicesTag(tag: String?) {
        _voicesSelectedTag.value = if (_voicesSelectedTag.value == tag) null else tag
    }

    fun duplicateVoiceProfile(profile: VoiceProfileEntity) {
        viewModelScope.launch {
            val copy = repository.duplicateVoiceProfile(profile, msg("কপি", "Copy"))
            _snackbarEvents.emit(msg("“${copy.name}” তৈরি হয়েছে", "Duplicated \"${copy.name}\""))
        }
    }

    // Add Voice Sheet & Preview-Before-Save flow
    fun openAddVoiceSheet() {
        _analysisState.value = VoiceAnalysisUiState.Idle
        _selectedSampleFile.value = null
        _selectedSampleLabel.value = null
        _selectedSampleDurationMs.value = 0L
        recorderManager.clearRecordedFile()
        _showAddVoiceSheet.value = true
    }

    fun closeAddVoiceSheet() {
        recorderManager.stopRecording()
        playerManager.stop()
        _showAddVoiceSheet.value = false
    }

    fun startRecording() {
        playerManager.stop()
        _selectedSampleFile.value = null
        _selectedSampleLabel.value = null
        _analysisState.value = VoiceAnalysisUiState.Idle
        recorderManager.startRecording()
    }

    fun stopRecording() {
        val file = recorderManager.stopRecording()
        if (file != null) {
            _selectedSampleFile.value = file
            _selectedSampleMime.value = "audio/mp4"
            _selectedSampleLabel.value = msg("রেকর্ড করা নমুনা অডিও", "Recorded voice sample")
            _selectedSampleDurationMs.value = AudioTrimmer.getAudioDurationMs(file)
                .takeIf { it > 0L } ?: recordingState.value.elapsedMs
        }
    }

    fun importAudioUri(uri: Uri) {
        viewModelScope.launch {
            try {
                playerManager.stop()
                recorderManager.stopRecording()
                val (copiedFile, mime) = repository.copyAudioUriToInternal(uri)
                val displayName = repository.getDisplayNameFromUri(uri) ?: copiedFile.name
                _selectedSampleFile.value = copiedFile
                _selectedSampleMime.value = mime
                _selectedSampleLabel.value = displayName
                _selectedSampleDurationMs.value = AudioTrimmer.getAudioDurationMs(copiedFile)
                _analysisState.value = VoiceAnalysisUiState.Idle
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Failed to import audio URI", e)
                _snackbarEvents.emit(e.localizedMessage ?: msg("অডিও ফাইল ইমপোর্ট করা যায়নি।", "Failed to import audio."))
            }
        }
    }

    fun trimSelectedSample(startMs: Long, endMs: Long) {
        val source = _selectedSampleFile.value ?: return
        viewModelScope.launch {
            playerManager.stop()
            val samplesDir = File(getApplication<Application>().filesDir, "audio/samples")
            val result = AudioTrimmer.trimAudio(source, startMs, endMs, samplesDir)
            result.onSuccess { trimmed ->
                val newDur = AudioTrimmer.getAudioDurationMs(trimmed).takeIf { it > 0L } ?: (endMs - startMs)
                _selectedSampleFile.value = trimmed
                _selectedSampleDurationMs.value = newDur
                _selectedSampleMime.value = if (trimmed.extension.equals("wav", true)) "audio/wav" else "audio/mp4"
                _selectedSampleLabel.value = msg("ট্রিম করা নমুনা অডিও", "Trimmed voice sample")
                _snackbarEvents.emit(msg("অডিও ট্রিম করা হয়েছে!", "Sample trimmed!"))
            }.onFailure { err ->
                _snackbarEvents.emit(err.localizedMessage ?: msg("ট্রিম করা যায়নি।", "Could not trim sample."))
            }
        }
    }

    fun clearSelectedSample() {
        playerManager.stop()
        recorderManager.clearRecordedFile()
        _selectedSampleFile.value = null
        _selectedSampleLabel.value = null
        _selectedSampleDurationMs.value = 0L
        _analysisState.value = VoiceAnalysisUiState.Idle
    }

    fun analyzeVoiceForReview(voiceName: String) {
        val trimmedName = voiceName.trim()
        val file = _selectedSampleFile.value
        if (trimmedName.isEmpty()) {
            _analysisState.value = VoiceAnalysisUiState.Error(msg("কণ্ঠের একটি নাম লিখুন।", "Please enter a voice name."))
            return
        }
        if (file == null || !file.exists()) {
            _analysisState.value = VoiceAnalysisUiState.Error(msg("একটি অডিও নমুনা রেকর্ড বা আপলোড করুন।", "Record or upload an audio sample first."))
            return
        }
        val durationMs = recordingState.value.elapsedMs.takeIf { it > 0L } ?: 0L

        viewModelScope.launch {
            _analysisState.value = VoiceAnalysisUiState.Analyzing
            try {
                val analysis = repository.analyzeVoiceSampleOnly(
                    voiceName = trimmedName,
                    sampleFile = file,
                    mimeType = _selectedSampleMime.value,
                )
                _analysisState.value = VoiceAnalysisUiState.ReviewReady(
                    voiceName = trimmedName,
                    analysis = analysis,
                    sampleFile = file,
                    durationMs = durationMs,
                )
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Voice analysis timed out", e)
                _analysisState.value = VoiceAnalysisUiState.Error(msg("বিশ্লেষণের সময় শেষ হয়েছে।", "Voice analysis timed out."))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Voice analysis failed", e)
                _analysisState.value = VoiceAnalysisUiState.Error(
                    formatAiErrorMessage(e, _appLanguage.value == AppLanguage.BN, msg("কণ্ঠ বিশ্লেষণ করা যায়নি।", "Voice analysis failed."))
                )
            }
        }
    }

    fun generateReviewPreview(
        baseVoiceName: String,
        styleInstructionEn: String,
        warmthLevel: Float,
        pitchOffsetSemitones: Int,
    ) {
        val current = _analysisState.value as? VoiceAnalysisUiState.ReviewReady ?: return
        viewModelScope.launch {
            _analysisState.value = current.copy(isGeneratingPreview = true, previewError = null)
            try {
                val langCode = if (current.analysis.languageHint.startsWith("en")) "en-US" else "bn-BD"
                val previewFile = repository.generateVoicePreviewClip(
                    baseVoiceName = baseVoiceName,
                    styleInstructionEn = styleInstructionEn,
                    warmthLevel = warmthLevel,
                    pitchOffsetSemitones = pitchOffsetSemitones,
                    languageCode = langCode,
                )
                _analysisState.value = current.copy(
                    previewFile = previewFile,
                    isGeneratingPreview = false,
                    previewError = null,
                )
                playerManager.togglePlay("review_preview_audio", previewFile.absolutePath) { err ->
                    viewModelScope.launch { _snackbarEvents.emit(err) }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Preview generation failed", e)
                _analysisState.value = current.copy(
                    isGeneratingPreview = false,
                    previewError = formatAiErrorMessage(e, _appLanguage.value == AppLanguage.BN, msg("প্রিভিউ তৈরি করা যায়নি।", "Could not generate preview.")),
                )
            }
        }
    }

    fun confirmSaveAnalyzedVoice(
        voiceName: String,
        overrideBaseVoice: String,
        overrideStyleEn: String,
        warmthLevel: Float,
        pitchOffsetSemitones: Int,
    ) {
        val current = _analysisState.value as? VoiceAnalysisUiState.ReviewReady ?: return
        val colorIdx = (profiles.value.count { !it.isPreset }) % 4
        viewModelScope.launch {
            val saved = repository.saveAnalyzedVoiceProfile(
                voiceName = voiceName.ifBlank { current.voiceName },
                sampleFile = current.sampleFile,
                durationMs = current.durationMs,
                analysis = current.analysis,
                overrideBaseVoice = overrideBaseVoice,
                overrideStyleEn = overrideStyleEn,
                warmthLevel = warmthLevel,
                pitchOffsetSemitones = pitchOffsetSemitones,
                accentColorIndex = colorIdx,
            )
            _selectedVoiceId.value = saved.id
            closeAddVoiceSheet()
            _snackbarEvents.emit(
                msg("“${saved.name}” সফলভাবে সংরক্ষিত হয়েছে!", "Saved \"${saved.name}\" to your voices!")
            )
        }
    }

    fun synthesizeSpeech() {
        val voice = activeVoice.value
        if (voice == null) {
            _synthesisState.value = SynthesisUiState.Error(msg("একটি কণ্ঠ নির্বাচন করুন।", "Select a voice first."))
            return
        }
        val script = _scriptText.value.trim()
        if (script.isEmpty()) {
            _synthesisState.value = SynthesisUiState.Error(msg("কিছু টেক্সট লিখুন।", "Enter text to synthesize."))
            return
        }

        viewModelScope.launch {
            _synthesisState.value = SynthesisUiState.Generating
            try {
                val clip = repository.synthesizeAndSaveClip(
                    voice = voice,
                    scriptText = script,
                    toneLabelBn = _selectedTone.value.labelBn,
                    toneInstructionEn = _selectedTone.value.instructionEn,
                    paceLabelBn = _selectedPace.value.labelBn,
                    paceInstructionEn = _selectedPace.value.instructionEn,
                    languageCode = _selectedLanguageCode.value,
                    musicTrackId = _musicTrackId.value,
                    musicVolume = _musicVolume.value,
                    masteringOptions = _masteringOptions.value,
                    pronunciationRules = pronunciationRules.value,
                )
                _synthesisState.value = SynthesisUiState.Success(clip)
                refreshStorageStats()
                playerManager.togglePlay("clip_${clip.id}", clip.audioFilePath) { err ->
                    viewModelScope.launch { _snackbarEvents.emit(err) }
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Speech synthesis timed out", e)
                _synthesisState.value = SynthesisUiState.Error(
                    msg("ভয়েস তৈরির সময় শেষ হয়েছে।", "Speech generation timed out.")
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Speech synthesis failed", e)
                _synthesisState.value = SynthesisUiState.Error(
                    formatAiErrorMessage(e, _appLanguage.value == AppLanguage.BN, msg("ভয়েস তৈরি করা যায়নি।", "Could not generate speech."))
                )
            }
        }
    }

    // Library controls
    fun updateLibrarySearch(query: String) {
        _librarySearchQuery.value = query
    }

    fun selectLibraryCategory(category: LibraryCategory) {
        _libraryCategory.value = category
    }

    fun setLibraryFilter(voiceId: Long?) {
        _libraryFilterVoiceId.value = voiceId
    }

    fun toggleFavoriteClip(clip: GeneratedClipEntity) {
        viewModelScope.launch {
            val nextFav = !clip.isFavorite
            repository.setClipFavorite(clip.id, nextFav)
            // Keep active studio/podcast success card in sync visually
            val s = _synthesisState.value
            if (s is SynthesisUiState.Success && s.clip.id == clip.id) {
                _synthesisState.value = SynthesisUiState.Success(s.clip.copy(isFavorite = nextFav))
            }
            val p = _podcastSynthState.value
            if (p is SynthesisUiState.Success && p.clip.id == clip.id) {
                _podcastSynthState.value = SynthesisUiState.Success(p.clip.copy(isFavorite = nextFav))
            }
        }
    }

    fun reuseClipInStudio(clip: GeneratedClipEntity) {
        if (clip.isDialogue) {
            _currentTab.value = StudioTab.PODCAST
            val parsedLines = clip.scriptText.lines().mapIndexedNotNull { idx, raw ->
                val text = raw.substringAfter(":", raw).trim()
                if (text.isEmpty()) null
                else DialogueLine(id = nextLineId++, speakerSlot = if (idx % 2 == 0) 1 else 2, text = text)
            }
            if (parsedLines.isNotEmpty()) {
                _dialogueLines.value = parsedLines
            }
            _podcastLanguageCode.value = clip.languageCode
            _podcastMusicTrackId.value = clip.musicTrackId
            if (clip.musicVolume > 0f) _podcastMusicVolume.value = clip.musicVolume
        } else {
            _scriptText.value = clip.scriptText
            _selectedVoiceId.value = clip.voiceProfileId
            _selectedLanguageCode.value = clip.languageCode
            VOICE_TONE_PRESETS.firstOrNull { it.labelBn == clip.toneLabelBn }?.let { _selectedTone.value = it }
            VOICE_PACE_PRESETS.firstOrNull { it.labelBn == clip.paceLabelBn }?.let { _selectedPace.value = it }
            _musicTrackId.value = clip.musicTrackId
            if (clip.musicVolume > 0f) _musicVolume.value = clip.musicVolume
            _currentTab.value = StudioTab.STUDIO
        }
        viewModelScope.launch {
            _snackbarEvents.emit(msg("স্ক্রিপ্টটি স্টুডিওতে লোড করা হয়েছে", "Loaded script into Studio"))
        }
    }

    fun togglePlayClip(clip: GeneratedClipEntity) {
        if (_isPlaylistActive.value && playlistQueue.none { it.id == clip.id }) {
            _isPlaylistActive.value = false
            playlistQueue = emptyList()
        }
        playerManager.togglePlay("clip_${clip.id}", clip.audioFilePath) { err ->
            viewModelScope.launch { _snackbarEvents.emit(err) }
        }
    }

    fun togglePlaySample(key: String, filePath: String) {
        playerManager.togglePlay(key, filePath) { err ->
            viewModelScope.launch { _snackbarEvents.emit(err) }
        }
    }

    fun seekPlayback(key: String, fraction: Float) {
        playerManager.seekToFraction(key, fraction)
    }

    fun skipPlaybackBy(key: String, deltaMs: Long) {
        playerManager.skipByMs(key, deltaMs)
    }

    fun togglePlaybackLoop() {
        val looping = playerManager.toggleLoop()
        viewModelScope.launch {
            _snackbarEvents.emit(
                if (looping) msg("লুপ প্লেব্যাক চালু", "Loop playback on")
                else msg("লুপ প্লেব্যাক বন্ধ", "Loop playback off")
            )
        }
    }

    // Library Bulk Selection
    fun toggleLibrarySelectionMode() {
        val next = !_isLibrarySelectionMode.value
        _isLibrarySelectionMode.value = next
        if (!next) _selectedClipIds.value = emptySet()
    }

    fun toggleClipSelection(clipId: Long) {
        val cur = _selectedClipIds.value
        _selectedClipIds.value = if (clipId in cur) cur - clipId else cur + clipId
    }

    fun selectAllClips(clipIds: List<Long>) {
        _selectedClipIds.value = clipIds.toSet()
    }

    fun clearClipSelection() {
        _selectedClipIds.value = emptySet()
        _isLibrarySelectionMode.value = false
    }

    fun combineSelectedClips(title: String) {
        val ids = _selectedClipIds.value
        val toCombine = allClips.value.filter { it.id in ids }
        if (toCombine.size < 2) {
            viewModelScope.launch {
                _snackbarEvents.emit(msg("কমপক্ষে ২টি ক্লিপ নির্বাচন করুন।", "Select at least 2 clips."))
            }
            return
        }
        viewModelScope.launch {
            runCatching {
                val episode = repository.combineClipsAsEpisode(toCombine, title)
                clearClipSelection()
                refreshStorageStats()
                _snackbarEvents.emit(msg("“${episode.customTitle}” তৈরি হয়েছে!", "Created \"${episode.customTitle}\"!"))
                playerManager.togglePlay("clip_${episode.id}", episode.audioFilePath) { err ->
                    viewModelScope.launch { _snackbarEvents.emit(err) }
                }
            }.onFailure { err ->
                Log.e(TAG, "Combine clips failed", err)
                _snackbarEvents.emit(err.localizedMessage ?: msg("ক্লিপগুলো জোড়া দেওয়া যায়নি।", "Could not combine clips."))
            }
        }
    }

    fun shareSelectedClips(context: Context) {
        val ids = _selectedClipIds.value
        val selected = allClips.value.filter { it.id in ids }
        if (selected.isEmpty()) return
        if (selected.size == 1) {
            shareAudioClip(context, selected.first())
            return
        }
        runCatching {
            val uris = ArrayList<Uri>(
                selected.mapNotNull { clip ->
                    val f = File(clip.audioFilePath)
                    if (f.exists()) FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", f) else null
                }
            )
            if (uris.isEmpty()) {
                viewModelScope.launch { _snackbarEvents.emit(msg("অডিও ফাইল পাওয়া যায়নি।", "Audio files not found.")) }
                return
            }
            val intent = Intent(Intent.ACTION_SEND_MULTIPLE).apply {
                type = "audio/wav"
                putParcelableArrayListExtra(Intent.EXTRA_STREAM, uris)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, msg("ক্লিপগুলো শেয়ার করুন", "Share selected clips")))
        }.onFailure { e ->
            Log.e(TAG, "Failed multi-share", e)
            viewModelScope.launch { _snackbarEvents.emit(msg("শেয়ার করা যায়নি।", "Could not share clips.")) }
        }
    }

    fun deleteSelectedClips() {
        val ids = _selectedClipIds.value
        val toDelete = allClips.value.filter { it.id in ids }
        if (toDelete.isEmpty()) return
        viewModelScope.launch {
            if (toDelete.any { playbackState.value.activeKey == "clip_${it.id}" }) playerManager.stop()
            repository.removeClipRecordsOnly(toDelete)
            clearClipSelection()
            refreshStorageStats()
            _actionSnackbarEvents.emit(
                SnackbarEvent(
                    message = msg("${toDelete.size}টি ক্লিপ মুছে ফেলা হয়েছে", "Deleted ${toDelete.size} clips"),
                    actionLabel = msg("ফিরিয়ে আনুন", "Undo"),
                    onAction = {
                        viewModelScope.launch {
                            repository.restoreClips(toDelete)
                            refreshStorageStats()
                        }
                    },
                    onDismissed = {
                        viewModelScope.launch {
                            repository.deleteClipFiles(toDelete)
                            refreshStorageStats()
                        }
                    },
                )
            )
        }
    }

    fun cyclePlaybackSpeed() {
        val speed = playerManager.cycleSpeed()
        viewModelScope.launch {
            _snackbarEvents.emit(msg("প্লেব্যাক গতি: ${speed}x", "Playback speed: ${speed}x"))
        }
    }

    fun renameClip(clip: GeneratedClipEntity, newTitle: String) {
        val trimmed = newTitle.trim()
        viewModelScope.launch {
            repository.renameClip(clip.id, trimmed)
            val s = _synthesisState.value
            if (s is SynthesisUiState.Success && s.clip.id == clip.id) {
                _synthesisState.value = SynthesisUiState.Success(s.clip.copy(customTitle = trimmed))
            }
            val p = _podcastSynthState.value
            if (p is SynthesisUiState.Success && p.clip.id == clip.id) {
                _podcastSynthState.value = SynthesisUiState.Success(p.clip.copy(customTitle = trimmed))
            }
            _snackbarEvents.emit(msg("নাম পরিবর্তন করা হয়েছে", "Clip renamed"))
        }
    }

    fun clearTempAudioCache() {
        viewModelScope.launch {
            val freed = repository.clearTempAudioCache()
            refreshStorageStats()
            val kb = (freed / 1024L).coerceAtLeast(0L)
            _snackbarEvents.emit(msg("ক্যাশ পরিষ্কার হয়েছে (${kb} KB খালি)", "Cleared ${kb} KB of temp previews"))
        }
    }

    fun deleteVoiceProfile(profile: VoiceProfileEntity) {
        if (profile.isPreset) return
        viewModelScope.launch {
            playerManager.stop()
            repository.removeProfileRecordOnly(profile)
            if (_selectedVoiceId.value == profile.id) _selectedVoiceId.value = null
            refreshStorageStats()
            _actionSnackbarEvents.emit(
                SnackbarEvent(
                    message = msg("“${profile.name}” মুছে ফেলা হয়েছে", "Deleted \"${profile.name}\""),
                    actionLabel = msg("ফিরিয়ে আনুন", "Undo"),
                    onAction = {
                        viewModelScope.launch {
                            repository.restoreVoiceProfile(profile)
                            refreshStorageStats()
                        }
                    },
                    onDismissed = {
                        viewModelScope.launch {
                            // Only remove file if no duplicate profile shares this sample path
                            val stillReferenced = profiles.value.any { it.sampleFilePath == profile.sampleFilePath }
                            if (!stillReferenced) repository.deleteCustomProfileFiles(profile)
                            refreshStorageStats()
                        }
                    },
                )
            )
        }
    }

    fun deleteClip(clip: GeneratedClipEntity) {
        viewModelScope.launch {
            if (playbackState.value.activeKey == "clip_${clip.id}") playerManager.stop()
            repository.removeClipRecordOnly(clip)
            val s = _synthesisState.value
            if (s is SynthesisUiState.Success && s.clip.id == clip.id) _synthesisState.value = SynthesisUiState.Idle
            val p = _podcastSynthState.value
            if (p is SynthesisUiState.Success && p.clip.id == clip.id) _podcastSynthState.value = SynthesisUiState.Idle
            refreshStorageStats()
            _actionSnackbarEvents.emit(
                SnackbarEvent(
                    message = msg("ক্লিপটি মুছে ফেলা হয়েছে", "Clip deleted"),
                    actionLabel = msg("ফিরিয়ে আনুন", "Undo"),
                    onAction = {
                        viewModelScope.launch {
                            repository.restoreClips(listOf(clip))
                            refreshStorageStats()
                        }
                    },
                    onDismissed = {
                        viewModelScope.launch {
                            repository.deleteClipFiles(listOf(clip))
                            refreshStorageStats()
                        }
                    },
                )
            )
        }
    }

    fun saveClipToDownloads(context: Context, clip: GeneratedClipEntity) {
        viewModelScope.launch {
            val result = AudioExportHelper.saveWavToDownloads(
                context = context,
                sourcePath = clip.audioFilePath,
                baseLabel = if (clip.isDialogue) "SwarPodcast" else "SwarClone",
            )
            result.onSuccess { path ->
                _snackbarEvents.emit(msg("সংরক্ষিত: $path", "Saved to $path"))
            }.onFailure { err ->
                _snackbarEvents.emit(err.localizedMessage ?: msg("সেভ করা যায়নি।", "Could not save file."))
            }
        }
    }

    fun shareAudioClip(context: Context, clip: GeneratedClipEntity) {
        val file = File(clip.audioFilePath)
        if (!file.exists()) {
            viewModelScope.launch { _snackbarEvents.emit(msg("অডিও ফাইল পাওয়া যায়নি।", "Audio file not found.")) }
            return
        }
        runCatching {
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "audio/wav"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_TEXT, clip.scriptText)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(shareIntent, msg("ভয়েস ক্লিপ শেয়ার করুন", "Share voice clip")))
        }.onFailure { e ->
            Log.e(TAG, "Failed to share audio clip", e)
            viewModelScope.launch { _snackbarEvents.emit(msg("শেয়ার করা যায়নি।", "Could not share clip.")) }
        }
    }

    fun copyScriptToClipboard(context: Context, text: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("SwarClone Script", text))
        viewModelScope.launch { _snackbarEvents.emit(msg("টেক্সট কপি করা হয়েছে", "Script copied")) }
    }

    override fun onCleared() {
        super.onCleared()
        recorderManager.release()
        playerManager.release()
    }
}
