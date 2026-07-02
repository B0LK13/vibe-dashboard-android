package com.vibecoding.android.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.vibecoding.android.data.local.dao.AiPromptDao
import com.vibecoding.android.data.local.dao.BlockerDao
import com.vibecoding.android.data.local.dao.BuildEventDao
import com.vibecoding.android.data.local.dao.GoalDao
import com.vibecoding.android.data.local.dao.InsightDao
import com.vibecoding.android.data.local.dao.NoteDao
import com.vibecoding.android.data.local.dao.ObjectiveDao
import com.vibecoding.android.data.local.dao.PendingMutationDao
import com.vibecoding.android.data.local.dao.ProjectDao
import com.vibecoding.android.data.local.dao.RouterAnalyticsDao
import com.vibecoding.android.data.local.dao.SessionDao
import com.vibecoding.android.data.local.dao.TelemetryEventDao
import com.vibecoding.android.data.local.entity.AiPromptEntity
import com.vibecoding.android.data.local.entity.BlockerEntity
import com.vibecoding.android.data.local.entity.BuildEventEntity
import com.vibecoding.android.data.local.entity.GoalEntity
import com.vibecoding.android.data.local.entity.InsightEntity
import com.vibecoding.android.data.local.entity.NoteEntity
import com.vibecoding.android.data.local.entity.ObjectiveEntity
import com.vibecoding.android.data.local.entity.PendingMutationEntity
import com.vibecoding.android.data.local.entity.ProjectEntity
import com.vibecoding.android.data.local.entity.RouterAnalyticsEntity
import com.vibecoding.android.data.local.entity.SessionEntity
import com.vibecoding.android.data.local.entity.TelemetryEventEntity
import com.vibecoding.android.data.local.migration.MIGRATION_1_2
import com.vibecoding.android.data.local.migration.MIGRATION_2_3
import com.vibecoding.android.data.local.migration.MIGRATION_3_4
import com.vibecoding.android.data.local.migration.MIGRATION_4_5
import com.vibecoding.android.data.local.migration.MIGRATION_5_6
import com.vibecoding.android.data.local.migration.MIGRATION_6_7
import com.vibecoding.android.data.local.migration.MIGRATION_7_8
import com.vibecoding.android.data.local.migration.MIGRATION_8_9
import com.vibecoding.android.data.local.migration.MIGRATION_9_10
import com.vibecoding.android.data.local.migration.MIGRATION_10_11
import com.vibecoding.android.data.local.migration.MIGRATION_11_12

@Database(
    entities = [
        SessionEntity::class,
        AiPromptEntity::class,
        GoalEntity::class,
        InsightEntity::class,
        PendingMutationEntity::class,
        RouterAnalyticsEntity::class,
        ProjectEntity::class,
        NoteEntity::class,
        BlockerEntity::class,
        BuildEventEntity::class,
        ObjectiveEntity::class,
        TelemetryEventEntity::class
    ],
    version = 12,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class VibeDatabase : RoomDatabase() {

    abstract fun sessionDao(): SessionDao
    abstract fun aiPromptDao(): AiPromptDao
    abstract fun goalDao(): GoalDao
    abstract fun insightDao(): InsightDao
    abstract fun noteDao(): NoteDao
    abstract fun objectiveDao(): ObjectiveDao
    abstract fun blockerDao(): BlockerDao
    abstract fun buildEventDao(): BuildEventDao
    abstract fun pendingMutationDao(): PendingMutationDao
    abstract fun routerAnalyticsDao(): RouterAnalyticsDao
    abstract fun projectDao(): ProjectDao
    abstract fun telemetryEventDao(): TelemetryEventDao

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
                .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6, MIGRATION_6_7, MIGRATION_7_8, MIGRATION_8_9, MIGRATION_9_10, MIGRATION_10_11, MIGRATION_11_12)
                .build()
        }
    }
}
