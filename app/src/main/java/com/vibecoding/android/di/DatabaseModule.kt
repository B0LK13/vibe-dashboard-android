package com.vibecoding.android.di

import android.content.Context
import com.vibecoding.android.data.local.VibeDatabase
import com.vibecoding.android.data.local.dao.AiPromptDao
import com.vibecoding.android.data.local.dao.GoalDao
import com.vibecoding.android.data.local.dao.InsightDao
import com.vibecoding.android.data.local.dao.PendingMutationDao
import com.vibecoding.android.data.local.dao.RouterAnalyticsDao
import com.vibecoding.android.data.local.dao.SessionDao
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
    fun providePendingMutationDao(database: VibeDatabase): PendingMutationDao =
        database.pendingMutationDao()

    @Provides
    fun provideRouterAnalyticsDao(database: VibeDatabase): RouterAnalyticsDao =
        database.routerAnalyticsDao()
}
