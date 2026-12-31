package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface VoiceDao {
    @Query("SELECT * FROM voice_profiles ORDER BY isPinned DESC, isPreset ASC, createdAt DESC")
    fun observeAllProfiles(): Flow<List<VoiceProfileEntity>>

    @Query("UPDATE voice_profiles SET isPinned = :isPinned WHERE id = :id")
    suspend fun setProfilePinned(id: Long, isPinned: Boolean)

    @Query("SELECT COUNT(*) FROM voice_profiles WHERE isPreset = 1")
    suspend fun countPresetProfiles(): Int

    @Query("SELECT * FROM voice_profiles WHERE id = :id LIMIT 1")
    suspend fun getProfileById(id: Long): VoiceProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: VoiceProfileEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfiles(profiles: List<VoiceProfileEntity>)

    @Update
    suspend fun updateProfile(profile: VoiceProfileEntity)

    @Query("DELETE FROM voice_profiles WHERE id = :id AND isPreset = 0")
    suspend fun deleteCustomProfile(id: Long)

    @Query("SELECT * FROM generated_clips ORDER BY createdAt DESC")
    fun observeAllClips(): Flow<List<GeneratedClipEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertClip(clip: GeneratedClipEntity): Long

    @Query("UPDATE generated_clips SET isFavorite = :isFavorite WHERE id = :id")
    suspend fun setClipFavorite(id: Long, isFavorite: Boolean)

    @Query("UPDATE generated_clips SET customTitle = :title WHERE id = :id")
    suspend fun renameClip(id: Long, title: String)

    @Query("DELETE FROM generated_clips WHERE id = :id")
    suspend fun deleteClipById(id: Long)

    @Query("DELETE FROM generated_clips WHERE id IN (:ids)")
    suspend fun deleteClipsByIds(ids: List<Long>)

    @Query("SELECT * FROM script_drafts ORDER BY createdAt DESC")
    fun observeAllDrafts(): Flow<List<ScriptDraftEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDraft(draft: ScriptDraftEntity): Long

    @Query("DELETE FROM script_drafts WHERE id = :id")
    suspend fun deleteDraftById(id: Long)

    @Query("SELECT * FROM pronunciation_rules ORDER BY createdAt DESC")
    fun observePronunciationRules(): Flow<List<PronunciationRuleEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPronunciationRule(rule: PronunciationRuleEntity): Long

    @Query("DELETE FROM pronunciation_rules WHERE id = :id")
    suspend fun deletePronunciationRuleById(id: Long)

    @Query("SELECT * FROM podcast_templates ORDER BY createdAt DESC")
    fun observePodcastTemplates(): Flow<List<PodcastTemplateEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPodcastTemplate(template: PodcastTemplateEntity): Long

    @Query("DELETE FROM podcast_templates WHERE id = :id")
    suspend fun deletePodcastTemplateById(id: Long)
}
