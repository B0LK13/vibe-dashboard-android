package com.vibecoding.android.data.local.migration

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Adds the objectives table for tracking Android features and milestones per project.
 */
val MIGRATION_10_11 = object : Migration(10, 11) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `objectives` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `projectId` INTEGER NOT NULL,
                `title` TEXT NOT NULL,
                `description` TEXT NOT NULL DEFAULT '',
                `statusOrdinal` INTEGER NOT NULL DEFAULT 0,
                `priorityOrdinal` INTEGER NOT NULL DEFAULT 0,
                `targetDate` INTEGER,
                `completedAt` INTEGER,
                `createdAt` INTEGER NOT NULL,
                `updatedAt` INTEGER NOT NULL,
                FOREIGN KEY(`projectId`) REFERENCES `projects`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
            )
            """.trimIndent()
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_objectives_projectId` ON `objectives` (`projectId`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_objectives_statusOrdinal` ON `objectives` (`statusOrdinal`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_objectives_priorityOrdinal` ON `objectives` (`priorityOrdinal`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_objectives_updatedAt` ON `objectives` (`updatedAt`)")
    }
}
