package com.vibecoding.android.data.local.migration

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Adds the telemetry_events table for ingesting normalized local telemetry events.
 */
val MIGRATION_11_12 = object : Migration(11, 12) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `telemetry_events` (
                `id` TEXT PRIMARY KEY NOT NULL,
                `timestampEpochMillis` INTEGER NOT NULL,
                `source` TEXT NOT NULL,
                `type` TEXT NOT NULL,
                `repoPath` TEXT,
                `projectId` INTEGER,
                `durationMs` INTEGER,
                `status` TEXT,
                `title` TEXT,
                `summary` TEXT,
                `payloadJson` TEXT NOT NULL DEFAULT '{}',
                `processed` INTEGER NOT NULL DEFAULT 0
            )
            """.trimIndent()
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_telemetry_events_timestampEpochMillis` ON `telemetry_events` (`timestampEpochMillis`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_telemetry_events_source` ON `telemetry_events` (`source`)")
    }
}
