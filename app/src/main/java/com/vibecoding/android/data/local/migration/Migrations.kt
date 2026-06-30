package com.vibecoding.android.data.local.migration

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `insights` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `title` TEXT NOT NULL,
                `description` TEXT NOT NULL,
                `typeOrdinal` INTEGER NOT NULL,
                `generatedAt` INTEGER NOT NULL,
                `relatedVibeOrdinal` INTEGER,
                `relatedMoodOrdinal` INTEGER,
                `isRead` INTEGER NOT NULL DEFAULT 0
            )
            """.trimIndent()
        )
    }
}
