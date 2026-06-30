package com.vibecoding.android.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.vibecoding.android.data.local.dao.AiPromptDao
import com.vibecoding.android.data.local.dao.GoalDao
import com.vibecoding.android.data.local.dao.InsightDao
import com.vibecoding.android.data.local.dao.PendingMutationDao
import com.vibecoding.android.data.local.dao.RouterAnalyticsDao
import com.vibecoding.android.data.local.dao.SessionDao
import com.vibecoding.android.data.local.entity.AiPromptEntity
import com.vibecoding.android.data.local.entity.GoalEntity
import com.vibecoding.android.data.local.entity.InsightEntity
import com.vibecoding.android.data.local.entity.PendingMutationEntity
import com.vibecoding.android.data.local.entity.RouterAnalyticsEntity
import com.vibecoding.android.data.local.entity.SessionEntity
import com.vibecoding.android.data.local.migration.MIGRATION_1_2
import com.vibecoding.android.data.local.migration.MIGRATION_2_3
import com.vibecoding.android.data.local.migration.MIGRATION_3_4

@Database(
    entities = [
        SessionEntity::class,
        AiPromptEntity::class,
        GoalEntity::class,
        InsightEntity::class,
        PendingMutationEntity::class,
        RouterAnalyticsEntity::class
    ],
    version = 4,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class VibeDatabase : RoomDatabase() {

    abstract fun sessionDao(): SessionDao
    abstract fun aiPromptDao(): AiPromptDao
    abstract fun goalDao(): GoalDao
    abstract fun insightDao(): InsightDao
    abstract fun pendingMutationDao(): PendingMutationDao
    abstract fun routerAnalyticsDao(): RouterAnalyticsDao

    companion object {
        private const val DATABASE_NAME = "vibe_coding.db"

        @Volatile
        private var INSTANCE: VibeDatabase? = null

        fun getInstance(context: Context): VibeDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: buildDatabase(context).also { INSTANCE = it }
            }
        }

        private fun buildDatabase(context: Context): VibeDatabase {
            return Room.databaseBuilder(
                context.applicationContext,
                VibeDatabase::class.java,
                DATABASE_NAME
            )
                .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
                .build()
        }
    }
}
