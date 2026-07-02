package com.vibecoding.android.di

import android.content.Context
import com.vibecoding.android.data.local.VibeDatabase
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
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): VibeDatabase {
        return VibeDatabase.getInstance(context)
    }

    @Provides
    fun provideSessionDao(database: VibeDatabase): SessionDao = database.sessionDao()

    @Provides
    fun provideAiPromptDao(database: VibeDatabase): AiPromptDao = database.aiPromptDao()

    @Provides
    fun provideGoalDao(database: VibeDatabase): GoalDao = database.goalDao()

    @Provides
    fun provideInsightDao(database: VibeDatabase): InsightDao = database.insightDao()

    @Provides
    fun provideNoteDao(database: VibeDatabase): NoteDao = database.noteDao()

    @Provides
    fun provideObjectiveDao(database: VibeDatabase): ObjectiveDao = database.objectiveDao()

    @Provides
    fun provideBlockerDao(database: VibeDatabase): BlockerDao = database.blockerDao()

    @Provides
    fun provideBuildEventDao(database: VibeDatabase): BuildEventDao = database.buildEventDao()

    @Provides
    fun providePendingMutationDao(database: VibeDatabase): PendingMutationDao =
        database.pendingMutationDao()

    @Provides
    fun provideRouterAnalyticsDao(database: VibeDatabase): RouterAnalyticsDao =
        database.routerAnalyticsDao()

    @Provides
    fun provideProjectDao(database: VibeDatabase): ProjectDao = database.projectDao()

    @Provides
    fun provideTelemetryEventDao(database: VibeDatabase): TelemetryEventDao =
        database.telemetryEventDao()
}
