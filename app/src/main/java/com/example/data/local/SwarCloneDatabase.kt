package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

private val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE voice_profiles ADD COLUMN warmthLevel REAL NOT NULL DEFAULT 0.55")
        db.execSQL("ALTER TABLE voice_profiles ADD COLUMN pitchOffsetSemitones INTEGER NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE generated_clips ADD COLUMN isFavorite INTEGER NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE generated_clips ADD COLUMN isDialogue INTEGER NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE generated_clips ADD COLUMN musicTrackId TEXT NOT NULL DEFAULT 'none'")
        db.execSQL("ALTER TABLE generated_clips ADD COLUMN musicVolume REAL NOT NULL DEFAULT 0.0")
    }
}

private val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE generated_clips ADD COLUMN customTitle TEXT NOT NULL DEFAULT ''")
    }
}

private val MIGRATION_3_4 = object : Migration(3, 4) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE voice_profiles ADD COLUMN tagsCsv TEXT NOT NULL DEFAULT ''")
        db.execSQL("ALTER TABLE generated_clips ADD COLUMN masteringPresetId TEXT NOT NULL DEFAULT 'clean'")
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `script_drafts` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `title` TEXT NOT NULL,
                `scriptText` TEXT NOT NULL,
                `languageCode` TEXT NOT NULL,
                `createdAt` INTEGER NOT NULL
            )
            """.trimIndent()
        )
    }
}

private val MIGRATION_4_5 = object : Migration(4, 5) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE voice_profiles ADD COLUMN isPinned INTEGER NOT NULL DEFAULT 0")
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `pronunciation_rules` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `findWord` TEXT NOT NULL,
                `replaceWith` TEXT NOT NULL,
                `createdAt` INTEGER NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `podcast_templates` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `title` TEXT NOT NULL,
                `languageCode` TEXT NOT NULL,
                `turnsJson` TEXT NOT NULL,
                `createdAt` INTEGER NOT NULL
            )
            """.trimIndent()
        )
    }
}

@Database(
    entities = [
        VoiceProfileEntity::class,
        GeneratedClipEntity::class,
        ScriptDraftEntity::class,
        PronunciationRuleEntity::class,
        PodcastTemplateEntity::class,
    ],
    version = 5,
    exportSchema = false,
)
abstract class SwarCloneDatabase : RoomDatabase() {
    abstract fun voiceDao(): VoiceDao

    companion object {
        @Volatile
        private var INSTANCE: SwarCloneDatabase? = null

        fun getInstance(context: Context): SwarCloneDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    SwarCloneDatabase::class.java,
                    "swar_clone.db",
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
