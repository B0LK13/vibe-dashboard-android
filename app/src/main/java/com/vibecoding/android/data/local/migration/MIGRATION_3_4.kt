package com.vibecoding.android.data.local.migration

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Adds the router analytics table used to track VibeAiRouter decisions.
 */
val MIGRATION_3_4 = object : Migration(3, 4) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `router_analytics` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `requestType` TEXT NOT NULL,
                `chosenTier` TEXT NOT NULL,
                `complexityScore` INTEGER NOT NULL,
                `batteryPct` INTEGER NOT NULL,
                `isCharging` INTEGER NOT NULL,
                `networkType` TEXT NOT NULL,
                `isMetered` INTEGER NOT NULL,
                `latencyMs` INTEGER NOT NULL,
                `wasOverridden` INTEGER NOT NULL,
                `createdAt` INTEGER NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_router_analytics_createdAt` ON `router_analytics` (`createdAt`)")
    }
}
