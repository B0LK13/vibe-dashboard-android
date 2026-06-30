package com.vibecoding.android.di

import com.vibecoding.android.data.repository.AiPromptRepositoryImpl
import com.vibecoding.android.data.repository.GoalRepositoryImpl
import com.vibecoding.android.data.repository.InsightRepositoryImpl
import com.vibecoding.android.data.repository.SessionRepositoryImpl
import com.vibecoding.android.data.sync.PendingMutationRepositoryImpl
import com.vibecoding.android.data.sync.RemoteSyncDataSource
import com.vibecoding.android.data.sync.StubRemoteSyncDataSource
import com.vibecoding.android.domain.repository.AiPromptRepository
import com.vibecoding.android.domain.repository.GoalRepository
import com.vibecoding.android.domain.repository.InsightRepository
import com.vibecoding.android.domain.repository.PendingMutationRepository
import com.vibecoding.android.domain.repository.SessionRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindSessionRepository(
        impl: SessionRepositoryImpl
    ): SessionRepository

    @Binds
    @Singleton
    abstract fun bindAiPromptRepository(
        impl: AiPromptRepositoryImpl
    ): AiPromptRepository

    @Binds
    @Singleton
    abstract fun bindGoalRepository(
        impl: GoalRepositoryImpl
    ): GoalRepository

    @Binds
    @Singleton
    abstract fun bindInsightRepository(
        impl: InsightRepositoryImpl
    ): InsightRepository

    @Binds
    @Singleton
    abstract fun bindPendingMutationRepository(
        impl: PendingMutationRepositoryImpl
    ): PendingMutationRepository

    @Binds
    @Singleton
    abstract fun bindRemoteSyncDataSource(
        impl: StubRemoteSyncDataSource
    ): RemoteSyncDataSource
}
