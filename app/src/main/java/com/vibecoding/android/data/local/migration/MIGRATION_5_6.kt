package com.vibecoding.android.data.local.migration

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Adds prompt rating and usage counters for recommendation scoring.
 */
val MIGRATION_5_6 = object : Migration(5, 6) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE `ai_prompts` ADD COLUMN `rating` INTEGER NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE `ai_prompts` ADD COLUMN `usesCount` INTEGER NOT NULL DEFAULT 0")
    }
}
