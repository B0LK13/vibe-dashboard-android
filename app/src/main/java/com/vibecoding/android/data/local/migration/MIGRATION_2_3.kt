package com.vibecoding.android.data.local.migration

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Adds the pending-mutations queue used for offline edits.
 */
val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `pending_mutations` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `entityType` TEXT NOT NULL,
                `mutationType` TEXT NOT NULL,
                `payloadJson` TEXT NOT NULL,
                `localRecordId` INTEGER,
                `createdAt` INTEGER NOT NULL,
                `retryCount` INTEGER NOT NULL DEFAULT 0,
                `synced` INTEGER NOT NULL DEFAULT 0
            )
            """.trimIndent()
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_pending_mutations_synced` ON `pending_mutations` (`synced`)")
    }
}
