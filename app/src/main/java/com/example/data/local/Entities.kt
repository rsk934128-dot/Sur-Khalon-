package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "voice_profiles")
data class VoiceProfileEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val baseVoiceName: String,
    val pitchLabel: String,
    val estimatedPitchHz: Int,
    val toneSummaryBn: String,
    val cadenceLabel: String,
    val styleInstructionEn: String,
    val languageHint: String,
    val sampleFilePath: String?,
    val sampleDurationMs: Long,
    val matchScore: Int,
    val isPreset: Boolean,
    val accentColorIndex: Int,
    val warmthLevel: Float = 0.55f,
    val pitchOffsetSemitones: Int = 0,
    val tagsCsv: String = "",
    val isPinned: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "generated_clips")
data class GeneratedClipEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val voiceProfileId: Long,
    val voiceName: String,
    val baseVoiceName: String,
    val scriptText: String,
    val toneLabelBn: String,
    val paceLabelBn: String,
    val languageCode: String,
    val audioFilePath: String,
    val durationMs: Long,
    val waveformCsv: String,
    val isFavorite: Boolean = false,
    val isDialogue: Boolean = false,
    val musicTrackId: String = "none",
    val musicVolume: Float = 0f,
    val customTitle: String = "",
    val masteringPresetId: String = "clean",
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "script_drafts")
data class ScriptDraftEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val scriptText: String,
    val languageCode: String,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "pronunciation_rules")
data class PronunciationRuleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val findWord: String,
    val replaceWith: String,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "podcast_templates")
data class PodcastTemplateEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val languageCode: String,
    val turnsJson: String,
    val createdAt: Long = System.currentTimeMillis(),
)
