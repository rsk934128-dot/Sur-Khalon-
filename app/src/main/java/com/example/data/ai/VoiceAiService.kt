package com.example.data.ai

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.InlineDataPart
import com.google.firebase.ai.type.MultiSpeakerVoiceConfig
import com.google.firebase.ai.type.PublicPreviewAPI
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ResponseModality
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.SpeakerVoiceConfig
import com.google.firebase.ai.type.SpeechConfig
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.Voice
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "VoiceAiService"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L
private const val TTS_TIMEOUT_MS = 45_000L
private const val DIALOGUE_TTS_TIMEOUT_MS = 55_000L
private const val MAX_INLINE_AUDIO_BYTES = 18 * 1024 * 1024

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

val SUPPORTED_GEMINI_VOICES = listOf(
    "Kore",
    "Puck",
    "Charon",
    "Fenrir",
    "Aoede",
    "Leda",
    "Orus",
    "Zephyr",
    "Callirrhoe",
    "Autonoe",
    "Enceladus",
    "Iapetus",
    "Umbriel",
    "Despina",
    "Sulafat",
)

data class AnalyzedVoiceResult(
    val baseVoiceName: String,
    val pitchLabel: String,
    val estimatedPitchHz: Int,
    val toneSummaryBn: String,
    val cadenceLabel: String,
    val styleInstructionEn: String,
    val languageHint: String,
    val matchScore: Int,
)

data class SynthesizedAudioResult(
    val audioBytes: ByteArray,
    val mimeType: String?,
)

class VoiceAiService {

    private val voiceAnalysisSchema = Schema.obj(
        properties = mapOf(
            "baseVoiceName" to Schema.enumeration(
                values = SUPPORTED_GEMINI_VOICES,
                description = "Closest matching prebuilt studio voice name for the speaker's gender presentation, pitch register, warmth, and timbre.",
            ),
            "pitchLabel" to Schema.enumeration(
                values = listOf("গভীর", "মাঝারি-গভীর", "মাঝারি", "উজ্জ্বল", "তীক্ষ্ণ"),
                description = "Bengali label describing the speaker's vocal pitch register.",
            ),
            "estimatedPitchHz" to Schema.integer(
                description = "Estimated average fundamental vocal frequency (F0) in Hz, typically between 80 and 300.",
            ),
            "toneSummaryBn" to Schema.string(
                description = "Short natural Bengali description (1-2 sentences) of the speaker's warmth, texture, accent, clarity, and vocal personality.",
            ),
            "cadenceLabel" to Schema.enumeration(
                values = listOf("ধীরস্থির", "স্বাভাবিক", "প্রাণবন্ত", "দ্রুত"),
                description = "Bengali label describing speaking rhythm and pace.",
            ),
            "styleInstructionEn" to Schema.string(
                description = "Concise English voice direction describing exact timbre, warmth, breathiness, resonance, cadence, and intonation so TTS closely mimics this speaker's delivery.",
            ),
            "languageHint" to Schema.string(
                description = "Primary language detected in the sample, e.g. bn-BD, bn-IN, or en-US.",
            ),
            "matchScore" to Schema.integer(
                description = "Acoustic profile match quality score from 65 to 96 based on audio clarity and distinctiveness.",
            ),
        )
    )

    private fun analysisConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = voiceAnalysisSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryAnalysisModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = analysisConfig(ThinkingLevel.LOW),
        )
    }

    private val fallbackAnalysisModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = analysisConfig(ThinkingLevel.MINIMAL),
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T,
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient failure; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun analyzeVoiceSample(
        audioBytes: ByteArray,
        mimeType: String,
        voiceName: String,
    ): AnalyzedVoiceResult {
        if (audioBytes.isEmpty()) {
            throw IllegalArgumentException("অডিও ফাইলটি খালি। অনুগ্রহ করে আবার রেকর্ড বা নির্বাচন করুন।")
        }
        if (audioBytes.size > MAX_INLINE_AUDIO_BYTES) {
            throw IllegalArgumentException("অডিও ফাইলটি অনেক বড় (সর্বোচ্চ ১৮ MB)। ছোট একটি ক্লিপ ব্যবহার করুন।")
        }

        val normalizedMime = when {
            mimeType.startsWith("audio/") -> mimeType
            else -> "audio/mp4"
        }

        val analysisPrompt = content {
            inlineData(audioBytes, normalizedMime)
            text(
                """
                Analyze the speaker's voice characteristics in this audio sample named "$voiceName".
                Listen closely to:
                1. Gender presentation and fundamental pitch range (deep/resonant vs warm/mid vs bright/high).
                2. Voice texture (smooth, airy, velvety, crisp, gravelly, nasality, warmth).
                3. Speaking rhythm, pause habits, articulation clarity, and energy level.
                4. Primary language and accent (Bengali Bangladesh/West Bengal, English, etc.).

                Select the single closest prebuilt voice from the allowed enum:
                - Female voices: Kore (firm clear mid), Aoede (breezy warm natural), Leda (youthful soft), Zephyr (bright friendly), Callirrhoe (easy-going warm), Autonoe (bright expressive), Despina (smooth calm), Sulafat (warm rich).
                - Male voices: Charon (deep calm informative), Puck (upbeat lively mid), Fenrir (energetic resonant lower-mid), Orus (firm authoritative), Enceladus (breathy gentle), Iapetus (clear steady), Umbriel (relaxed mellow).

                Write toneSummaryBn in natural, warm Bengali. Write styleInstructionEn as a detailed English TTS direction to reproduce this exact vocal style, pacing, warmth, and cadence.
                """.trimIndent()
            )
        }

        val jsonText = runWithFallback(
            primary = primaryAnalysisModel,
            fallback = fallbackAnalysisModel,
        ) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(analysisPrompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }

        if (jsonText.isBlank()) {
            throw IllegalStateException("AI থেকে কোনো বিশ্লেষণ পাওয়া যায়নি। আবার চেষ্টা করুন।")
        }

        val json = JSONObject(jsonText)
        val matchedVoice = json.optString("baseVoiceName", "Kore")
            .takeIf { it in SUPPORTED_GEMINI_VOICES } ?: "Kore"

        return AnalyzedVoiceResult(
            baseVoiceName = matchedVoice,
            pitchLabel = json.optString("pitchLabel", "মাঝারি"),
            estimatedPitchHz = json.optInt("estimatedPitchHz", 165).coerceIn(75, 320),
            toneSummaryBn = json.optString(
                "toneSummaryBn",
                "স্পষ্ট ও উষ্ণ কণ্ঠস্বর, স্বাভাবিক গতি ও সাবলীল উচ্চারণ।"
            ),
            cadenceLabel = json.optString("cadenceLabel", "স্বাভাবিক"),
            styleInstructionEn = json.optString(
                "styleInstructionEn",
                "Speak with warm, clear, natural tone and steady conversational pacing."
            ),
            languageHint = json.optString("languageHint", "bn-BD"),
            matchScore = json.optInt("matchScore", 86).coerceIn(65, 96),
        )
    }

    private fun describeWarmthAndPitch(warmthLevel: Float, pitchOffsetSemitones: Int): String {
        val warmthDesc = when {
            warmthLevel >= 0.75f -> "extra warm, velvety, rich resonance"
            warmthLevel >= 0.45f -> "balanced natural warmth and clarity"
            else -> "crisp, bright, focused studio articulation"
        }
        val pitchDesc = when {
            pitchOffsetSemitones <= -3 -> "significantly lower, deeper chest register"
            pitchOffsetSemitones in -2..-1 -> "slightly lower, calmer pitch register"
            pitchOffsetSemitones in 1..2 -> "slightly brighter, higher pitch register"
            pitchOffsetSemitones >= 3 -> "noticeably higher, lighter energetic pitch"
            else -> "natural baseline pitch"
        }
        return "$warmthDesc; $pitchDesc"
    }

    @OptIn(PublicPreviewAPI::class)
    suspend fun synthesizeSpeech(
        scriptText: String,
        baseVoiceName: String,
        styleInstructionEn: String,
        warmthLevel: Float,
        pitchOffsetSemitones: Int,
        toneInstructionEn: String,
        paceInstructionEn: String,
        languageCode: String,
    ): SynthesizedAudioResult {
        if (scriptText.isBlank()) {
            throw IllegalArgumentException("অনুগ্রহ করে বলার জন্য কিছু টেক্সট লিখুন।")
        }

        val safeVoice = baseVoiceName.takeIf { it in SUPPORTED_GEMINI_VOICES } ?: "Kore"
        val ttsModel = Firebase.ai.generativeModel(
            modelName = "gemini-3.1-flash-tts-preview",
            generationConfig = generationConfig {
                responseModalities = listOf(ResponseModality.AUDIO)
                speechConfig = SpeechConfig(
                    voice = Voice(safeVoice),
                    languageCode = languageCode,
                )
            },
        )

        val acousticTweak = describeWarmthAndPitch(warmthLevel, pitchOffsetSemitones)
        val directedPrompt = buildString {
            appendLine("Voice style direction:")
            appendLine("- Speaker profile: $styleInstructionEn")
            appendLine("- Vocal tuning: $acousticTweak")
            appendLine("- Emotion and delivery: $toneInstructionEn")
            appendLine("- Pacing: $paceInstructionEn")
            appendLine("- Interpret inline bracketed tags like [laughter], [whispering], [sigh], [pause], [excited], [calmly] naturally as expressive vocal cues instead of reading them aloud.")
            appendLine("- Pronounce every word naturally and fluently in its native language (Bengali or English).")
            appendLine()
            appendLine("Speak ONLY the following text verbatim without reading any directions:")
            append(scriptText.trim())
        }

        val response = withTimeout(TTS_TIMEOUT_MS) {
            ttsModel.generateContent(directedPrompt)
        }

        val audioPart = response.candidates
            .firstOrNull()
            ?.content
            ?.parts
            ?.filterIsInstance<InlineDataPart>()
            ?.firstOrNull()

        if (audioPart != null && audioPart.inlineData.isNotEmpty()) {
            return SynthesizedAudioResult(
                audioBytes = audioPart.inlineData,
                mimeType = audioPart.mimeType,
            )
        }

        throw IllegalStateException("AI থেকে অডিও ডেটা পাওয়া যায়নি। অনুগ্রহ করে আবার চেষ্টা করুন।")
    }

    @OptIn(PublicPreviewAPI::class)
    suspend fun synthesizeDialogue(
        hostLabel: String,
        hostBaseVoice: String,
        hostStyleEn: String,
        guestLabel: String,
        guestBaseVoice: String,
        guestStyleEn: String,
        turns: List<Pair<String, String>>, // speakerLabel to line text
        languageCode: String,
    ): SynthesizedAudioResult {
        if (turns.isEmpty()) {
            throw IllegalArgumentException("পডকাস্ট তৈরি করতে অন্তত একটি সংলাপ লিখুন।")
        }

        val safeHostVoice = hostBaseVoice.takeIf { it in SUPPORTED_GEMINI_VOICES } ?: "Charon"
        val safeGuestVoice = guestBaseVoice.takeIf { it in SUPPORTED_GEMINI_VOICES } ?: "Aoede"

        val ttsModel = Firebase.ai.generativeModel(
            modelName = "gemini-3.1-flash-tts-preview",
            generationConfig = generationConfig {
                responseModalities = listOf(ResponseModality.AUDIO)
                speechConfig = SpeechConfig(
                    multiSpeakerVoiceConfig = MultiSpeakerVoiceConfig(
                        listOf(
                            SpeakerVoiceConfig(speaker = "Speaker1", voice = Voice(safeHostVoice)),
                            SpeakerVoiceConfig(speaker = "Speaker2", voice = Voice(safeGuestVoice)),
                        )
                    ),
                    languageCode = languageCode,
                )
            },
        )

        val formattedDialogue = buildString {
            appendLine("Read the following natural two-speaker podcast conversation aloud.")
            appendLine("Voice direction:")
            appendLine("- Speaker1 ($hostLabel): $hostStyleEn")
            appendLine("- Speaker2 ($guestLabel): $guestStyleEn")
            appendLine("- Interpret inline bracketed cues like [laughter], [whispering], [sigh], [pause], [excited], [calmly] naturally as performance cues instead of speaking the bracketed words.")
            appendLine("- Speak fluently in natural Bengali or English as written.")
            appendLine()
            turns.forEach { (speakerKey, text) ->
                appendLine("$speakerKey: ${text.trim()}")
            }
        }

        val response = withTimeout(DIALOGUE_TTS_TIMEOUT_MS) {
            ttsModel.generateContent(formattedDialogue)
        }

        val audioPart = response.candidates
            .firstOrNull()
            ?.content
            ?.parts
            ?.filterIsInstance<InlineDataPart>()
            ?.firstOrNull()

        if (audioPart != null && audioPart.inlineData.isNotEmpty()) {
            return SynthesizedAudioResult(
                audioBytes = audioPart.inlineData,
                mimeType = audioPart.mimeType,
            )
        }

        throw IllegalStateException("AI থেকে পডকাস্ট অডিও পাওয়া যায়নি। আবার চেষ্টা করুন।")
    }

    private fun textGenConfig(level: ThinkingLevel) = generationConfig {
        maxOutputTokens = 2048
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryTextModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = textGenConfig(ThinkingLevel.LOW),
        )
    }

    private val fallbackTextModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = textGenConfig(ThinkingLevel.MINIMAL),
        )
    }

    private val dialogueSchema = Schema.obj(
        properties = mapOf(
            "turns" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "speaker" to Schema.integer(description = "Speaker number: 1 for host, 2 for guest"),
                        "text" to Schema.string(description = "Spoken dialogue line, optionally including inline emotion cues like [laughter], [pause], [excited], [whispering]"),
                    )
                ),
                description = "Ordered conversational dialogue turns alternating naturally between speaker 1 and speaker 2",
            )
        )
    )

    private fun dialogueJsonConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = dialogueSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryDialogueModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = dialogueJsonConfig(ThinkingLevel.LOW),
        )
    }

    private val fallbackDialogueModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = dialogueJsonConfig(ThinkingLevel.MINIMAL),
        )
    }

    suspend fun writeVoiceoverScript(topic: String, languageCode: String, toneLabel: String): String {
        val langName = if (languageCode.startsWith("en")) "natural English" else "natural Bangladeshi Bengali (বাংলা)"
        val prompt = """
            Write a short, engaging, natural spoken voiceover script (2 to 4 sentences) in $langName about:
            "$topic"
            Tone/mood: $toneLabel.
            You may include 1 or 2 subtle inline audio cues like [pause], [laughter], or [excited] where fitting.
            Return ONLY the script text ready to be spoken aloud, with no title, quotes, or extra commentary.
        """.trimIndent()
        return runWithFallback(primaryTextModel, fallbackTextModel) { model ->
            val buf = StringBuilder()
            model.generateContentStream(prompt).collect { chunk -> buf.append(chunk.text.orEmpty()) }
            buf.toString().trim()
        }
    }

    suspend fun translateScript(text: String, targetLanguageCode: String): String {
        val targetLang = if (targetLanguageCode.startsWith("en")) "natural English" else "natural Bangladeshi Bengali (বাংলা)"
        val prompt = """
            Translate the following spoken script accurately into $targetLang while preserving any bracketed inline audio tags such as [laughter], [whispering], [sigh], [pause], [excited], [calmly] exactly in English brackets.
            Return ONLY the translated script with no explanations or markdown.

            Script:
            $text
        """.trimIndent()
        return runWithFallback(primaryTextModel, fallbackTextModel) { model ->
            val buf = StringBuilder()
            model.generateContentStream(prompt).collect { chunk -> buf.append(chunk.text.orEmpty()) }
            buf.toString().trim()
        }
    }

    suspend fun addEmotionTagsToScript(text: String): String {
        val prompt = """
            Enhance the following spoken script by inserting 2 to 4 fitting inline performance cues in square brackets chosen ONLY from: [laughter], [whispering], [sigh], [pause], [excited], [calmly].
            Do NOT change, translate, or remove any of the original words. Return ONLY the enhanced script.

            Script:
            $text
        """.trimIndent()
        return runWithFallback(primaryTextModel, fallbackTextModel) { model ->
            val buf = StringBuilder()
            model.generateContentStream(prompt).collect { chunk -> buf.append(chunk.text.orEmpty()) }
            buf.toString().trim()
        }
    }

    suspend fun polishScript(text: String, mode: String, languageCode: String): String {
        val langName = if (languageCode.startsWith("en")) "natural English" else "natural Bangladeshi Bengali (বাংলা)"
        val instruction = when (mode) {
            "shorten" -> "Make this script noticeably more concise and punchy (about 30-40% shorter) while preserving the core message and meaning."
            "punchy" -> "Rewrite this script to sound more vivid, engaging, warm, and compelling when spoken aloud, ideal for voiceover or storytelling."
            else -> "Fix any grammar, punctuation, spelling, or awkward phrasing so it flows smoothly and naturally when read aloud."
        }
        val prompt = """
            Polish the following spoken voiceover script in $langName.
            Goal: $instruction
            Preserve any existing bracketed inline audio tags like [laughter], [whispering], [sigh], [pause], [excited], [calmly] exactly in English brackets.
            Return ONLY the polished script with no title, quotes, or commentary.

            Script:
            $text
        """.trimIndent()
        return runWithFallback(primaryTextModel, fallbackTextModel) { model ->
            val buf = StringBuilder()
            model.generateContentStream(prompt).collect { chunk -> buf.append(chunk.text.orEmpty()) }
            buf.toString().trim()
        }
    }

    suspend fun generatePodcastDialogue(
        topic: String,
        hostName: String,
        guestName: String,
        languageCode: String,
        turnCount: Int,
    ): List<Pair<Int, String>> {
        val safeTurns = turnCount.coerceIn(3, 8)
        val langName = if (languageCode.startsWith("en")) "natural English" else "natural Bangladeshi Bengali (বাংলা)"
        val prompt = """
            Write an engaging, realistic, friendly $safeTurns-turn two-speaker podcast conversation in $langName about:
            "$topic"
            Speaker 1 (host): $hostName
            Speaker 2 (guest): $guestName
            Include 1 or 2 natural inline audio cues like [laughter], [pause], [excited] where realistic.
            Keep each line concise (1-2 spoken sentences) so it sounds snappy and authentic.
        """.trimIndent()

        val jsonText = runWithFallback(primaryDialogueModel, fallbackDialogueModel) { model ->
            val buf = StringBuilder()
            model.generateContentStream(prompt).collect { chunk -> buf.append(chunk.text.orEmpty()) }
            buf.toString()
        }
        val root = JSONObject(jsonText)
        val turnsArray = root.getJSONArray("turns")
        val results = mutableListOf<Pair<Int, String>>()
        for (i in 0 until turnsArray.length()) {
            val obj = turnsArray.getJSONObject(i)
            val speaker = if (obj.optInt("speaker", if (i % 2 == 0) 1 else 2) == 2) 2 else 1
            val line = obj.optString("text").trim()
            if (line.isNotEmpty()) {
                results.add(speaker to line)
            }
        }
        return results
    }
}
