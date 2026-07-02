package com.vibecoding.android.data.local.migration

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Adds the blockers table for capturing interruptions and lost time.
 */
val MIGRATION_7_8 = object : Migration(7, 8) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `blockers` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `sessionId` INTEGER NOT NULL,
                `categoryOrdinal` INTEGER NOT NULL DEFAULT 6,
                `description` TEXT NOT NULL DEFAULT '',
                `timeLostMinutes` INTEGER NOT NULL DEFAULT 0,
                `createdAt` INTEGER NOT NULL,
                FOREIGN KEY(`sessionId`) REFERENCES `sessions`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
            )
            """.trimIndent()
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_blockers_sessionId` ON `blockers` (`sessionId`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_blockers_categoryOrdinal` ON `blockers` (`categoryOrdinal`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_blockers_createdAt` ON `blockers` (`createdAt`)")
    }
}
