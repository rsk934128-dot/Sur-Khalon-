package com.example.data

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import com.example.data.ai.AnalyzedVoiceResult
import com.example.data.ai.VoiceAiService
import com.example.ensureFirebaseInitialized
import com.example.data.audio.AmbientMusicMixer
import com.example.data.audio.AudioMasteringProcessor
import com.example.data.audio.MasteringOptions
import com.example.data.audio.MasteringPreset
import com.example.data.audio.WavAudioUtils
import com.example.data.local.GeneratedClipEntity
import com.example.data.local.PodcastTemplateEntity
import com.example.data.local.PronunciationRuleEntity
import com.example.data.local.ScriptDraftEntity
import com.example.data.local.SwarCloneDatabase
import com.example.data.local.VoiceProfileEntity
import com.example.ui.DialogueLine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

class VoiceRepository(
    private val context: Context,
    private val aiService: VoiceAiService = VoiceAiService(),
) {
    private val dao = SwarCloneDatabase.getInstance(context).voiceDao()

    val profiles: Flow<List<VoiceProfileEntity>> = dao.observeAllProfiles()
    val clips: Flow<List<GeneratedClipEntity>> = dao.observeAllClips()
    val drafts: Flow<List<ScriptDraftEntity>> = dao.observeAllDrafts()
    val pronunciationRules: Flow<List<PronunciationRuleEntity>> = dao.observePronunciationRules()
    val podcastTemplates: Flow<List<PodcastTemplateEntity>> = dao.observePodcastTemplates()

    suspend fun ensurePresetVoicesSeeded() = withContext(Dispatchers.IO) {
        if (dao.countPresetProfiles() == 0) {
            val presets = listOf(
                VoiceProfileEntity(
                    name = "আরিফ · গভীর বার্তা",
                    baseVoiceName = "Charon",
                    pitchLabel = "গভীর",
                    estimatedPitchHz = 112,
                    toneSummaryBn = "গম্ভীর, শান্ত ও আত্মবিশ্বাসী স্টুডিও কণ্ঠ—সংবাদ পাঠ, ডকুমেন্টারি ও গভীর গল্পের জন্য দারুণ।",
                    cadenceLabel = "ধীরস্থির",
                    styleInstructionEn = "Warm, deep, calm, authoritative baritone voice with steady broadcast clarity and poised pauses.",
                    languageHint = "bn-BD",
                    sampleFilePath = null,
                    sampleDurationMs = 0L,
                    matchScore = 95,
                    isPreset = true,
                    accentColorIndex = 0,
                    warmthLevel = 0.72f,
                    pitchOffsetSemitones = -1,
                    tagsCsv = "সংবাদ,গল্প",
                    createdAt = 1L,
                ),
                VoiceProfileEntity(
                    name = "মায়া · কোমল স্বর",
                    baseVoiceName = "Aoede",
                    pitchLabel = "মাঝারি",
                    estimatedPitchHz = 205,
                    toneSummaryBn = "উষ্ণ, সাবলীল ও আন্তরিক কণ্ঠ—পডকাস্ট, অডিওবুক ও বন্ধুত্বপূর্ণ কথোপকথনের জন্য উপযুক্ত।",
                    cadenceLabel = "স্বাভাবিক",
                    styleInstructionEn = "Warm, breezy, soothing natural voice with soft expressive warmth and clear conversational flow.",
                    languageHint = "bn-BD",
                    sampleFilePath = null,
                    sampleDurationMs = 0L,
                    matchScore = 94,
                    isPreset = true,
                    accentColorIndex = 1,
                    warmthLevel = 0.68f,
                    pitchOffsetSemitones = 0,
                    tagsCsv = "পডকাস্ট,গল্প",
                    createdAt = 2L,
                ),
                VoiceProfileEntity(
                    name = "তানভীর · প্রাণবন্ত",
                    baseVoiceName = "Puck",
                    pitchLabel = "উজ্জ্বল",
                    estimatedPitchHz = 148,
                    toneSummaryBn = "চনমনে, স্পষ্ট ও এনার্জেটিক কণ্ঠ—ভিডিও ভয়েসওভার, রিলস ও উপস্থাপনার জন্য সেরা।",
                    cadenceLabel = "প্রাণবন্ত",
                    styleInstructionEn = "Upbeat, lively, energetic, smiling mid-register voice with crisp articulation and engaging rhythm.",
                    languageHint = "bn-BD",
                    sampleFilePath = null,
                    sampleDurationMs = 0L,
                    matchScore = 93,
                    isPreset = true,
                    accentColorIndex = 2,
                    warmthLevel = 0.45f,
                    pitchOffsetSemitones = 1,
                    tagsCsv = "বিজ্ঞাপন,ভিডিও",
                    createdAt = 3L,
                ),
                VoiceProfileEntity(
                    name = "নুসরাত · স্পষ্ট উপস্থাপিকা",
                    baseVoiceName = "Kore",
                    pitchLabel = "মাঝারি",
                    estimatedPitchHz = 192,
                    toneSummaryBn = "দৃঢ়, পরিষ্কার ও মার্জিত কণ্ঠ—টিউটোরিয়াল, ঘোষণা ও পেশাদার উপস্থাপনার জন্য আদর্শ।",
                    cadenceLabel = "স্বাভাবিক",
                    styleInstructionEn = "Firm, crisp, poised, articulate professional female voice with balanced resonance and clarity.",
                    languageHint = "bn-BD",
                    sampleFilePath = null,
                    sampleDurationMs = 0L,
                    matchScore = 94,
                    isPreset = true,
                    accentColorIndex = 3,
                    warmthLevel = 0.50f,
                    pitchOffsetSemitones = 0,
                    tagsCsv = "ক্লাস,সংবাদ",
                    createdAt = 4L,
                ),
            )
            dao.insertProfiles(presets)
        }
    }

    suspend fun copyAudioUriToInternal(uri: Uri): Pair<File, String> = withContext(Dispatchers.IO) {
        val resolver = context.contentResolver
        val mime = resolver.getType(uri) ?: "audio/mp4"
        val ext = when {
            mime.contains("wav") -> "wav"
            mime.contains("mpeg") || mime.contains("mp3") -> "mp3"
            mime.contains("ogg") -> "ogg"
            mime.contains("webm") -> "webm"
            else -> "m4a"
        }
        val dir = File(context.filesDir, "audio/samples").apply { mkdirs() }
        val target = File(dir, "imported_sample_${System.currentTimeMillis()}.$ext")
        resolver.openInputStream(uri)?.use { input ->
            target.outputStream().use { output ->
                input.copyTo(output)
            }
        } ?: throw IllegalStateException("অডিও ফাইলটি পড়া যায়নি।")
        target to mime
    }

    fun getDisplayNameFromUri(uri: Uri): String? {
        return runCatching {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                ?.use { cursor ->
                    if (cursor.moveToFirst()) cursor.getString(0) else null
                }
        }.getOrNull()
    }

    private fun requireFirebaseReady() {
        if (!ensureFirebaseInitialized(context)) {
            throw IllegalStateException(
                "Firebase কনফিগারেশন পাওয়া যায়নি। APK বিল্ড করার সময় app/google-services.json ফাইলটি যুক্ত করুন (অথবা GitHub Secret GOOGLE_SERVICES_JSON সেট করে নতুন APK তৈরি করুন)।"
            )
        }
    }

    suspend fun analyzeVoiceSampleOnly(
        voiceName: String,
        sampleFile: File,
        mimeType: String,
    ): AnalyzedVoiceResult = withContext(Dispatchers.IO) {
        requireFirebaseReady()
        val audioBytes = sampleFile.readBytes()
        aiService.analyzeVoiceSample(
            audioBytes = audioBytes,
            mimeType = mimeType,
            voiceName = voiceName.trim(),
        )
    }

    suspend fun generateVoicePreviewClip(
        baseVoiceName: String,
        styleInstructionEn: String,
        warmthLevel: Float,
        pitchOffsetSemitones: Int,
        languageCode: String,
    ): File = withContext(Dispatchers.IO) {
        requireFirebaseReady()
        val sampleLine = if (languageCode.startsWith("en")) {
            "Hello! This is a quick preview of your customized voice profile in SwarClone."
        } else {
            "নমস্কার! এটি স্বর ক্লোনে আপনার তৈরি করা কণ্ঠের একটি সংক্ষিপ্ত নমুনা। আশা করি আপনার ভালো লাগছে!"
        }
        val result = aiService.synthesizeSpeech(
            scriptText = sampleLine,
            baseVoiceName = baseVoiceName,
            styleInstructionEn = styleInstructionEn,
            warmthLevel = warmthLevel,
            pitchOffsetSemitones = pitchOffsetSemitones,
            toneInstructionEn = "Warm, natural, clear, friendly introduction",
            paceInstructionEn = "Comfortable natural conversational speed",
            languageCode = languageCode,
        )
        val wavBytes = WavAudioUtils.ensureWavBytes(result.audioBytes, result.mimeType)
        val previewDir = File(context.cacheDir, "voice_previews").apply { mkdirs() }
        val previewFile = File(previewDir, "preview_${System.currentTimeMillis()}.wav")
        previewFile.writeBytes(wavBytes)
        previewFile
    }

    suspend fun saveAnalyzedVoiceProfile(
        voiceName: String,
        sampleFile: File,
        durationMs: Long,
        analysis: AnalyzedVoiceResult,
        overrideBaseVoice: String,
        overrideStyleEn: String,
        warmthLevel: Float,
        pitchOffsetSemitones: Int,
        accentColorIndex: Int,
    ): VoiceProfileEntity = withContext(Dispatchers.IO) {
        val profile = VoiceProfileEntity(
            name = voiceName.trim(),
            baseVoiceName = overrideBaseVoice,
            pitchLabel = analysis.pitchLabel,
            estimatedPitchHz = analysis.estimatedPitchHz,
            toneSummaryBn = analysis.toneSummaryBn,
            cadenceLabel = analysis.cadenceLabel,
            styleInstructionEn = overrideStyleEn.trim().ifBlank { analysis.styleInstructionEn },
            languageHint = analysis.languageHint,
            sampleFilePath = sampleFile.absolutePath,
            sampleDurationMs = durationMs,
            matchScore = analysis.matchScore,
            isPreset = false,
            accentColorIndex = accentColorIndex,
            warmthLevel = warmthLevel,
            pitchOffsetSemitones = pitchOffsetSemitones,
            createdAt = System.currentTimeMillis(),
        )
        val newId = dao.insertProfile(profile)
        profile.copy(id = newId)
    }

    suspend fun updateVoiceProfile(profile: VoiceProfileEntity) = withContext(Dispatchers.IO) {
        dao.updateProfile(profile)
    }

    suspend fun setProfilePinned(id: Long, isPinned: Boolean) = withContext(Dispatchers.IO) {
        dao.setProfilePinned(id, isPinned)
    }

    private fun applyPronunciationRules(text: String, rules: List<PronunciationRuleEntity>): String {
        if (rules.isEmpty()) return text
        var result = text
        rules.forEach { rule ->
            val target = rule.findWord.trim()
            val replacement = rule.replaceWith.trim()
            if (target.isNotEmpty() && replacement.isNotEmpty()) {
                val isAsciiWord = target.all { it.code < 128 && (it.isLetterOrDigit() || it == '_' || it == '-') }
                result = if (isAsciiWord) {
                    Regex("\\b${Regex.escape(target)}\\b", RegexOption.IGNORE_CASE).replace(result, Regex.escapeReplacement(replacement))
                } else {
                    result.replace(target, replacement)
                }
            }
        }
        return result
    }

    suspend fun synthesizeAndSaveClip(
        voice: VoiceProfileEntity,
        scriptText: String,
        toneLabelBn: String,
        toneInstructionEn: String,
        paceLabelBn: String,
        paceInstructionEn: String,
        languageCode: String,
        musicTrackId: String,
        musicVolume: Float,
        masteringOptions: MasteringOptions = MasteringOptions(),
        pronunciationRules: List<PronunciationRuleEntity> = emptyList(),
    ): GeneratedClipEntity = withContext(Dispatchers.IO) {
        requireFirebaseReady()
        val spokenText = applyPronunciationRules(scriptText, pronunciationRules)
        val result = aiService.synthesizeSpeech(
            scriptText = spokenText,
            baseVoiceName = voice.baseVoiceName,
            styleInstructionEn = voice.styleInstructionEn,
            warmthLevel = voice.warmthLevel,
            pitchOffsetSemitones = voice.pitchOffsetSemitones,
            toneInstructionEn = toneInstructionEn,
            paceInstructionEn = paceInstructionEn,
            languageCode = languageCode,
        )

        val rawWav = WavAudioUtils.ensureWavBytes(result.audioBytes, result.mimeType)
        val masteredWav = AudioMasteringProcessor.processSpeechWav(rawWav, masteringOptions)
        val finalWav = AmbientMusicMixer.mixIntoWav(
            wavBytes = masteredWav,
            trackId = musicTrackId,
            volume = musicVolume,
            smartDucking = masteringOptions.smartDucking,
        )

        val outDir = File(context.filesDir, "audio/generated").apply { mkdirs() }
        val outFile = File(outDir, "swar_clone_${System.currentTimeMillis()}.wav")
        outFile.writeBytes(finalWav)

        val durationMs = WavAudioUtils.estimateWavDurationMs(finalWav)
        val peaks = WavAudioUtils.extractWaveformPeaks(finalWav, barCount = 36)

        val clip = GeneratedClipEntity(
            voiceProfileId = voice.id,
            voiceName = voice.name,
            baseVoiceName = voice.baseVoiceName,
            scriptText = scriptText.trim(),
            toneLabelBn = toneLabelBn,
            paceLabelBn = paceLabelBn,
            languageCode = languageCode,
            audioFilePath = outFile.absolutePath,
            durationMs = durationMs,
            waveformCsv = WavAudioUtils.peaksToCsv(peaks),
            isFavorite = false,
            isDialogue = false,
            musicTrackId = musicTrackId,
            musicVolume = musicVolume,
            masteringPresetId = masteringOptions.preset.id,
            createdAt = System.currentTimeMillis(),
        )
        val newId = dao.insertClip(clip)
        clip.copy(id = newId)
    }

    suspend fun synthesizeAndSaveDialogue(
        hostVoice: VoiceProfileEntity,
        guestVoice: VoiceProfileEntity,
        lines: List<DialogueLine>,
        languageCode: String,
        musicTrackId: String,
        musicVolume: Float,
        masteringOptions: MasteringOptions = MasteringOptions(),
        pronunciationRules: List<PronunciationRuleEntity> = emptyList(),
    ): GeneratedClipEntity = withContext(Dispatchers.IO) {
        requireFirebaseReady()
        val cleanedTurns = lines.mapNotNull { line ->
            val trimmed = line.text.trim()
            if (trimmed.isEmpty()) null
            else (if (line.speakerSlot == 1) "Speaker1" else "Speaker2") to trimmed
        }
        val spokenTurns = cleanedTurns.map { (speaker, text) ->
            speaker to applyPronunciationRules(text, pronunciationRules)
        }
        val result = aiService.synthesizeDialogue(
            hostLabel = hostVoice.name,
            hostBaseVoice = hostVoice.baseVoiceName,
            hostStyleEn = hostVoice.styleInstructionEn,
            guestLabel = guestVoice.name,
            guestBaseVoice = guestVoice.baseVoiceName,
            guestStyleEn = guestVoice.styleInstructionEn,
            turns = spokenTurns,
            languageCode = languageCode,
        )

        val rawWav = WavAudioUtils.ensureWavBytes(result.audioBytes, result.mimeType)
        val masteredWav = AudioMasteringProcessor.processSpeechWav(rawWav, masteringOptions)
        val finalWav = AmbientMusicMixer.mixIntoWav(
            wavBytes = masteredWav,
            trackId = musicTrackId,
            volume = musicVolume,
            smartDucking = masteringOptions.smartDucking,
        )

        val outDir = File(context.filesDir, "audio/generated").apply { mkdirs() }
        val outFile = File(outDir, "swar_podcast_${System.currentTimeMillis()}.wav")
        outFile.writeBytes(finalWav)

        val durationMs = WavAudioUtils.estimateWavDurationMs(finalWav)
        val peaks = WavAudioUtils.extractWaveformPeaks(finalWav, barCount = 36)
        val combinedScript = cleanedTurns.joinToString("\n") { (slot, text) ->
            val speakerName = if (slot == "Speaker1") hostVoice.name.substringBefore(" ·") else guestVoice.name.substringBefore(" ·")
            "$speakerName: $text"
        }

        val clip = GeneratedClipEntity(
            voiceProfileId = hostVoice.id,
            voiceName = "${hostVoice.name.substringBefore(" ·")} & ${guestVoice.name.substringBefore(" ·")}",
            baseVoiceName = "${hostVoice.baseVoiceName}/${guestVoice.baseVoiceName}",
            scriptText = combinedScript,
            toneLabelBn = "পডকাস্ট",
            paceLabelBn = "${cleanedTurns.size} সংলাপ",
            languageCode = languageCode,
            audioFilePath = outFile.absolutePath,
            durationMs = durationMs,
            waveformCsv = WavAudioUtils.peaksToCsv(peaks),
            isFavorite = false,
            isDialogue = true,
            musicTrackId = musicTrackId,
            musicVolume = musicVolume,
            masteringPresetId = masteringOptions.preset.id,
            createdAt = System.currentTimeMillis(),
        )
        val newId = dao.insertClip(clip)
        clip.copy(id = newId)
    }

    suspend fun setClipFavorite(clipId: Long, isFavorite: Boolean) = withContext(Dispatchers.IO) {
        dao.setClipFavorite(clipId, isFavorite)
    }

    suspend fun renameClip(clipId: Long, newTitle: String) = withContext(Dispatchers.IO) {
        dao.renameClip(clipId, newTitle.trim())
    }

    suspend fun writeScript(topic: String, languageCode: String, toneLabel: String): String =
        withContext(Dispatchers.IO) {
            requireFirebaseReady()
            aiService.writeVoiceoverScript(topic, languageCode, toneLabel)
        }

    suspend fun translateScript(text: String, targetLanguageCode: String): String =
        withContext(Dispatchers.IO) {
            requireFirebaseReady()
            aiService.translateScript(text, targetLanguageCode)
        }

    suspend fun addEmotionTags(text: String): String =
        withContext(Dispatchers.IO) {
            requireFirebaseReady()
            aiService.addEmotionTagsToScript(text)
        }

    suspend fun polishScript(text: String, mode: String, languageCode: String): String =
        withContext(Dispatchers.IO) {
            requireFirebaseReady()
            aiService.polishScript(text, mode, languageCode)
        }

    suspend fun savePronunciationRule(findWord: String, replaceWith: String): PronunciationRuleEntity =
        withContext(Dispatchers.IO) {
            val rule = PronunciationRuleEntity(
                findWord = findWord.trim(),
                replaceWith = replaceWith.trim(),
                createdAt = System.currentTimeMillis(),
            )
            val id = dao.insertPronunciationRule(rule)
            rule.copy(id = id)
        }

    suspend fun deletePronunciationRule(rule: PronunciationRuleEntity) = withContext(Dispatchers.IO) {
        dao.deletePronunciationRuleById(rule.id)
    }

    suspend fun savePodcastTemplate(
        title: String,
        languageCode: String,
        lines: List<DialogueLine>,
    ): PodcastTemplateEntity = withContext(Dispatchers.IO) {
        val array = JSONArray()
        lines.filter { it.text.isNotBlank() }.forEach { line ->
            array.put(
                JSONObject().apply {
                    put("speaker", line.speakerSlot)
                    put("text", line.text.trim())
                }
            )
        }
        val template = PodcastTemplateEntity(
            title = title.trim().ifBlank { "Custom Podcast (${lines.size} lines)" },
            languageCode = languageCode,
            turnsJson = array.toString(),
            createdAt = System.currentTimeMillis(),
        )
        val id = dao.insertPodcastTemplate(template)
        template.copy(id = id)
    }

    suspend fun deletePodcastTemplate(template: PodcastTemplateEntity) = withContext(Dispatchers.IO) {
        dao.deletePodcastTemplateById(template.id)
    }

    fun decodePodcastTemplateTurns(turnsJson: String): List<Pair<Int, String>> {
        return runCatching {
            val array = JSONArray(turnsJson)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    val speaker = if (obj.optInt("speaker", 1) == 2) 2 else 1
                    val text = obj.optString("text").trim()
                    if (text.isNotEmpty()) add(speaker to text)
                }
            }
        }.getOrDefault(emptyList())
    }

    suspend fun remasterSavedClip(
        clip: GeneratedClipEntity,
        options: MasteringOptions,
    ): GeneratedClipEntity = withContext(Dispatchers.IO) {
        val sourceFile = File(clip.audioFilePath)
        if (!sourceFile.exists()) {
            throw IllegalStateException("Original audio file not found.")
        }
        val sourceWav = sourceFile.readBytes()
        val remasteredWav = AudioMasteringProcessor.processSpeechWav(sourceWav, options)
        val outDir = File(context.filesDir, "audio/generated").apply { mkdirs() }
        val outFile = File(outDir, "swar_remaster_${System.currentTimeMillis()}.wav")
        outFile.writeBytes(remasteredWav)

        val durationMs = WavAudioUtils.estimateWavDurationMs(remasteredWav)
        val peaks = WavAudioUtils.extractWaveformPeaks(remasteredWav, barCount = 36)
        val baseTitle = clip.customTitle.ifBlank { clip.voiceName }.substringBefore(" · Remaster")
        val copy = clip.copy(
            id = 0,
            audioFilePath = outFile.absolutePath,
            durationMs = durationMs,
            waveformCsv = WavAudioUtils.peaksToCsv(peaks),
            customTitle = "$baseTitle · ${options.preset.labelEn}",
            masteringPresetId = options.preset.id,
            isFavorite = false,
            createdAt = System.currentTimeMillis(),
        )
        val newId = dao.insertClip(copy)
        copy.copy(id = newId)
    }

    suspend fun synthesizeLongStoryChapters(
        voice: VoiceProfileEntity,
        title: String,
        chapters: List<String>,
        toneLabelBn: String,
        toneInstructionEn: String,
        paceLabelBn: String,
        paceInstructionEn: String,
        languageCode: String,
        musicTrackId: String,
        musicVolume: Float,
        masteringOptions: MasteringOptions,
        pronunciationRules: List<PronunciationRuleEntity>,
        onProgress: (current: Int, total: Int) -> Unit,
    ): GeneratedClipEntity = withContext(Dispatchers.IO) {
        requireFirebaseReady()
        val cleanChapters = chapters.map { it.trim() }.filter { it.isNotEmpty() }
        if (cleanChapters.isEmpty()) {
            throw IllegalArgumentException("Please enter at least one story chapter.")
        }
        val tempDir = File(context.cacheDir, "chapter_parts_${System.currentTimeMillis()}").apply { mkdirs() }
        val partFiles = mutableListOf<File>()
        try {
            cleanChapters.forEachIndexed { index, chapterText ->
                onProgress(index + 1, cleanChapters.size)
                val spoken = applyPronunciationRules(chapterText, pronunciationRules)
                val result = aiService.synthesizeSpeech(
                    scriptText = spoken,
                    baseVoiceName = voice.baseVoiceName,
                    styleInstructionEn = voice.styleInstructionEn,
                    warmthLevel = voice.warmthLevel,
                    pitchOffsetSemitones = voice.pitchOffsetSemitones,
                    toneInstructionEn = toneInstructionEn,
                    paceInstructionEn = paceInstructionEn,
                    languageCode = languageCode,
                )
                val rawWav = WavAudioUtils.ensureWavBytes(result.audioBytes, result.mimeType)
                val masteredPart = AudioMasteringProcessor.processSpeechWav(
                    rawWav,
                    masteringOptions.copy(fadeInOut = false),
                )
                val partFile = File(tempDir, "chapter_${index + 1}.wav")
                partFile.writeBytes(masteredPart)
                partFiles.add(partFile)
            }

            val stitchedWav = AudioMasteringProcessor.stitchWavFiles(partFiles, pauseMs = 650)
            val fadedWav = if (masteringOptions.fadeInOut) {
                AudioMasteringProcessor.processSpeechWav(
                    stitchedWav,
                    MasteringOptions(preset = MasteringPreset.CLEAN, autoTrimSilence = false, fadeInOut = true, smartDucking = false),
                )
            } else {
                stitchedWav
            }
            val finalWav = AmbientMusicMixer.mixIntoWav(
                wavBytes = fadedWav,
                trackId = musicTrackId,
                volume = musicVolume,
                smartDucking = masteringOptions.smartDucking,
            )

            val outDir = File(context.filesDir, "audio/generated").apply { mkdirs() }
            val outFile = File(outDir, "swar_story_${System.currentTimeMillis()}.wav")
            outFile.writeBytes(finalWav)

            val durationMs = WavAudioUtils.estimateWavDurationMs(finalWav)
            val peaks = WavAudioUtils.extractWaveformPeaks(finalWav, barCount = 36)
            val combinedText = cleanChapters.mapIndexed { i, text -> "[Ch ${i + 1}] $text" }.joinToString("\n\n")

            val storyClip = GeneratedClipEntity(
                voiceProfileId = voice.id,
                voiceName = voice.name,
                baseVoiceName = voice.baseVoiceName,
                scriptText = combinedText,
                toneLabelBn = "অডিওবুক",
                paceLabelBn = "${cleanChapters.size} অধ্যায়",
                languageCode = languageCode,
                audioFilePath = outFile.absolutePath,
                durationMs = durationMs,
                waveformCsv = WavAudioUtils.peaksToCsv(peaks),
                isFavorite = false,
                isDialogue = false,
                musicTrackId = musicTrackId,
                musicVolume = musicVolume,
                customTitle = title.trim().ifBlank { "Story (${cleanChapters.size} chapters)" },
                masteringPresetId = masteringOptions.preset.id,
                createdAt = System.currentTimeMillis(),
            )
            val newId = dao.insertClip(storyClip)
            storyClip.copy(id = newId)
        } finally {
            runCatching { tempDir.deleteRecursively() }
        }
    }

    suspend fun generatePodcastScript(
        topic: String,
        hostName: String,
        guestName: String,
        languageCode: String,
        turnCount: Int,
    ): List<Pair<Int, String>> = withContext(Dispatchers.IO) {
        requireFirebaseReady()
        aiService.generatePodcastDialogue(topic, hostName, guestName, languageCode, turnCount)
    }

    suspend fun getOrCreateMusicPreviewFile(trackId: String): File = withContext(Dispatchers.IO) {
        val dir = File(context.cacheDir, "music_previews").apply { mkdirs() }
        val file = File(dir, "preview_${trackId}.wav")
        if (!file.exists() || file.length() < 100L) {
            file.writeBytes(AmbientMusicMixer.generatePreviewWav(trackId))
        }
        file
    }

    suspend fun getStorageStats(): StorageStats = withContext(Dispatchers.IO) {
        val generatedBytes = dirSize(File(context.filesDir, "audio/generated"))
        val samplesBytes = dirSize(File(context.filesDir, "audio/samples"))
        val cacheBytes = dirSize(File(context.cacheDir, "voice_previews")) +
            dirSize(File(context.cacheDir, "music_previews"))
        StorageStats(
            generatedBytes = generatedBytes,
            samplesBytes = samplesBytes,
            cacheBytes = cacheBytes,
        )
    }

    suspend fun clearTempAudioCache(): Long = withContext(Dispatchers.IO) {
        val voicePreviews = File(context.cacheDir, "voice_previews")
        val musicPreviews = File(context.cacheDir, "music_previews")
        val freed = dirSize(voicePreviews) + dirSize(musicPreviews)
        runCatching { voicePreviews.deleteRecursively() }
        runCatching { musicPreviews.deleteRecursively() }
        freed
    }

    private fun dirSize(dir: File): Long {
        if (!dir.exists()) return 0L
        return dir.walkTopDown().filter { it.isFile }.sumOf { it.length() }
    }

    suspend fun saveScriptDraft(title: String, scriptText: String, languageCode: String): ScriptDraftEntity =
        withContext(Dispatchers.IO) {
            val draft = ScriptDraftEntity(
                title = title.trim().ifBlank { scriptText.trim().take(28) },
                scriptText = scriptText.trim(),
                languageCode = languageCode,
                createdAt = System.currentTimeMillis(),
            )
            val id = dao.insertDraft(draft)
            draft.copy(id = id)
        }

    suspend fun deleteScriptDraft(draft: ScriptDraftEntity) = withContext(Dispatchers.IO) {
        dao.deleteDraftById(draft.id)
    }

    suspend fun duplicateVoiceProfile(profile: VoiceProfileEntity, copySuffix: String): VoiceProfileEntity =
        withContext(Dispatchers.IO) {
            val copy = profile.copy(
                id = 0,
                name = "${profile.name.substringBefore(" ($copySuffix")} ($copySuffix)",
                isPreset = false,
                // Share path reference safely; delete only if no other profile references it
                createdAt = System.currentTimeMillis(),
            )
            val newId = dao.insertProfile(copy)
            copy.copy(id = newId)
        }

    suspend fun combineClipsAsEpisode(clips: List<GeneratedClipEntity>, title: String): GeneratedClipEntity =
        withContext(Dispatchers.IO) {
            val ordered = clips.sortedBy { it.createdAt }
            val files = ordered.map { File(it.audioFilePath) }
            val stitchedWav = AudioMasteringProcessor.stitchWavFiles(files, pauseMs = 450)
            val outDir = File(context.filesDir, "audio/generated").apply { mkdirs() }
            val outFile = File(outDir, "swar_episode_${System.currentTimeMillis()}.wav")
            outFile.writeBytes(stitchedWav)

            val durationMs = WavAudioUtils.estimateWavDurationMs(stitchedWav)
            val peaks = WavAudioUtils.extractWaveformPeaks(stitchedWav, barCount = 36)
            val combinedScript = ordered.joinToString("\n\n") { c ->
                val label = c.customTitle.ifBlank { c.voiceName }
                "[$label]\n${c.scriptText}"
            }

            val episode = GeneratedClipEntity(
                voiceProfileId = ordered.first().voiceProfileId,
                voiceName = "${ordered.size} Clips Combined",
                baseVoiceName = "Merged",
                scriptText = combinedScript,
                toneLabelBn = "এপিসোড",
                paceLabelBn = "${ordered.size} ক্লিপ",
                languageCode = ordered.first().languageCode,
                audioFilePath = outFile.absolutePath,
                durationMs = durationMs,
                waveformCsv = WavAudioUtils.peaksToCsv(peaks),
                isFavorite = false,
                isDialogue = true,
                customTitle = title.trim().ifBlank { "Combined Episode (${ordered.size})" },
                masteringPresetId = ordered.first().masteringPresetId,
                createdAt = System.currentTimeMillis(),
            )
            val newId = dao.insertClip(episode)
            episode.copy(id = newId)
        }

    suspend fun removeProfileRecordOnly(profile: VoiceProfileEntity) = withContext(Dispatchers.IO) {
        if (!profile.isPreset) {
            dao.deleteCustomProfile(profile.id)
        }
    }

    suspend fun restoreVoiceProfile(profile: VoiceProfileEntity) = withContext(Dispatchers.IO) {
        dao.insertProfile(profile)
    }

    suspend fun deleteCustomProfileFiles(profile: VoiceProfileEntity) = withContext(Dispatchers.IO) {
        if (!profile.isPreset) {
            profile.sampleFilePath?.let { path -> runCatching { File(path).delete() } }
        }
    }

    suspend fun removeClipRecordOnly(clip: GeneratedClipEntity) = withContext(Dispatchers.IO) {
        dao.deleteClipById(clip.id)
    }

    suspend fun removeClipRecordsOnly(clips: List<GeneratedClipEntity>) = withContext(Dispatchers.IO) {
        dao.deleteClipsByIds(clips.map { it.id })
    }

    suspend fun restoreClips(clips: List<GeneratedClipEntity>) = withContext(Dispatchers.IO) {
        clips.forEach { dao.insertClip(it) }
    }

    suspend fun deleteClipFiles(clips: List<GeneratedClipEntity>) = withContext(Dispatchers.IO) {
        clips.forEach { c -> runCatching { File(c.audioFilePath).delete() } }
    }

    suspend fun deleteCustomProfile(profile: VoiceProfileEntity) = withContext(Dispatchers.IO) {
        if (!profile.isPreset) {
            profile.sampleFilePath?.let { path -> runCatching { File(path).delete() } }
            dao.deleteCustomProfile(profile.id)
        }
    }

    suspend fun deleteClip(clip: GeneratedClipEntity) = withContext(Dispatchers.IO) {
        runCatching { File(clip.audioFilePath).delete() }
        dao.deleteClipById(clip.id)
    }
}

data class StorageStats(
    val generatedBytes: Long = 0L,
    val samplesBytes: Long = 0L,
    val cacheBytes: Long = 0L,
) {
    val totalBytes: Long get() = generatedBytes + samplesBytes + cacheBytes
}
