package com.example.ui

import com.example.data.ai.AnalyzedVoiceResult
import com.example.data.local.GeneratedClipEntity
import java.io.File

enum class StudioTab {
    STUDIO,
    PODCAST,
    VOICES,
    LIBRARY,
}

enum class VoiceInputMode {
    RECORD,
    UPLOAD,
}

enum class LibraryCategory {
    ALL,
    FAVORITES,
    SINGLE,
    PODCAST,
}

enum class LibrarySortOption(val labelBn: String, val labelEn: String) {
    NEWEST("নতুন আগে", "Newest"),
    OLDEST("পুরনো আগে", "Oldest"),
    LONGEST("দীর্ঘ আগে", "Longest"),
    SHORTEST("ছোট আগে", "Shortest"),
    TITLE_AZ("নাম (A-Z)", "Title A-Z"),
}

data class SpeechEstimate(
    val wordCount: Int,
    val estimatedSeconds: Int,
) {
    val formattedDuration: String
        get() {
            val mins = estimatedSeconds / 60
            val secs = estimatedSeconds % 60
            return if (mins > 0) "${mins}m ${secs}s" else "${secs}s"
        }
}

fun estimateSpeechStats(text: String, languageCode: String): SpeechEstimate {
    val stripped = text.replace(Regex("\\[[^\\]]*]"), " ").trim()
    if (stripped.isEmpty()) return SpeechEstimate(0, 0)
    val words = stripped.split(Regex("\\s+")).count { it.isNotBlank() }
    val wpm = if (languageCode.startsWith("en")) 150.0 else 135.0
    val seconds = if (words == 0) 0 else kotlin.math.ceil((words / wpm) * 60.0).toInt().coerceAtLeast(1)
    return SpeechEstimate(wordCount = words, estimatedSeconds = seconds)
}

fun splitTextIntoChapters(rawText: String): List<String> {
    val trimmed = rawText.trim()
    if (trimmed.isEmpty()) return emptyList()
    val byDivider = trimmed.split(Regex("(?m)^\\s*-{3,}\\s*$")).map { it.trim() }.filter { it.isNotEmpty() }
    if (byDivider.size > 1) return byDivider
    val byParagraph = trimmed.split(Regex("\\n\\s*\\n+")).map { it.trim() }.filter { it.isNotEmpty() }
    if (byParagraph.size > 1) return byParagraph
    return listOf(trimmed)
}

data class TonePreset(
    val id: String,
    val labelBn: String,
    val labelEn: String,
    val instructionEn: String,
)

data class PacePreset(
    val id: String,
    val labelBn: String,
    val labelEn: String,
    val instructionEn: String,
)

data class ScriptTemplate(
    val labelBn: String,
    val labelEn: String,
    val text: String,
    val languageCode: String,
)

val VOICE_TONE_PRESETS = listOf(
    TonePreset("natural", "স্বাভাবিক", "Natural", "Natural, authentic, warm conversational delivery"),
    TonePreset("joyful", "উচ্ছ্বসিত", "Cheerful", "Cheerful, warm, smiling, upbeat and expressive energy"),
    TonePreset("calm", "শান্ত ও কোমল", "Calm", "Soft, soothing, calm, gentle and heartfelt delivery"),
    TonePreset("dramatic", "গম্ভীর ও নাটকীয়", "Dramatic", "Deep, resonant, dramatic storytelling with intentional pauses"),
    TonePreset("news", "সংবাদ পাঠ", "News", "Crisp, clear, authoritative broadcast news anchor delivery"),
)

val VOICE_PACE_PRESETS = listOf(
    PacePreset("slow", "ধীর", "Slow", "Speak slowly and deliberately with clear pauses between phrases"),
    PacePreset("normal", "স্বাভাবিক", "Normal", "Speak at a comfortable, natural conversational speed"),
    PacePreset("fast", "দ্রুত", "Fast", "Speak briskly and fluently with lively energy"),
)

val SCRIPT_TEMPLATES = listOf(
    ScriptTemplate(
        labelBn = "শুভেচ্ছা",
        labelEn = "Greeting",
        text = "আসসালামু আলাইকুম! কেমন আছেন? আজকের দিনটি আপনার জন্য আনন্দময় ও সুন্দর হোক।",
        languageCode = "bn-BD",
    ),
    ScriptTemplate(
        labelBn = "গল্প",
        labelEn = "Story",
        text = "সেই শান্ত বিকেলে নদীর পাড়ে [pause] হালকা বাতাস বইছিল, আর দূরে সূর্য ডুবছিল সোনালি আভা ছড়িয়ে।",
        languageCode = "bn-BD",
    ),
    ScriptTemplate(
        labelBn = "ভিডিও ইন্ট্রো",
        labelEn = "Intro",
        text = "স্বাগতম সবাইকে! [excited] আজকের এই ভিডিওতে আমরা দেখবো কীভাবে এআই দিয়ে দারুণ ভয়েস তৈরি করা যায়।",
        languageCode = "bn-BD",
    ),
    ScriptTemplate(
        labelBn = "English",
        labelEn = "English",
        text = "Hello and welcome to SwarClone. [calmly] Your voice, captured with warmth and clarity.",
        languageCode = "en-US",
    ),
)

sealed interface SynthesisUiState {
    data object Idle : SynthesisUiState
    data object Generating : SynthesisUiState
    data class Success(val clip: GeneratedClipEntity) : SynthesisUiState
    data class Error(val message: String) : SynthesisUiState
}

sealed interface VoiceAnalysisUiState {
    data object Idle : VoiceAnalysisUiState
    data object Analyzing : VoiceAnalysisUiState
    data class ReviewReady(
        val voiceName: String,
        val analysis: AnalyzedVoiceResult,
        val sampleFile: File,
        val durationMs: Long,
        val previewFile: File? = null,
        val isGeneratingPreview: Boolean = false,
        val previewError: String? = null,
    ) : VoiceAnalysisUiState
    data class Error(val message: String) : VoiceAnalysisUiState
}
