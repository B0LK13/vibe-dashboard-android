package com.vibecoding.android.di

import com.vibecoding.android.data.export.LocalFileExportWriter
import com.vibecoding.android.data.local.preferences.MorningBriefPreferencesImpl
import com.vibecoding.android.data.repository.AiPromptRepositoryImpl
import com.vibecoding.android.data.util.SystemMonotonicClock
import com.vibecoding.android.data.repository.BlockerRepositoryImpl
import com.vibecoding.android.data.repository.BuildEventRepositoryImpl
import com.vibecoding.android.data.repository.GoalRepositoryImpl
import com.vibecoding.android.data.repository.InsightRepositoryImpl
import com.vibecoding.android.data.repository.NoteRepositoryImpl
import com.vibecoding.android.data.repository.ObjectiveRepositoryImpl
import com.vibecoding.android.data.repository.ProjectRepositoryImpl
import com.vibecoding.android.data.repository.SessionRepositoryImpl
import com.vibecoding.android.data.repository.TelemetryRepositoryImpl
import com.vibecoding.android.data.sync.PendingMutationRepositoryImpl
import com.vibecoding.android.data.sync.RemoteSyncDataSource
import com.vibecoding.android.data.sync.StubRemoteSyncDataSource
import com.vibecoding.android.domain.repository.AiPromptRepository
import com.vibecoding.android.domain.repository.BlockerRepository
import com.vibecoding.android.domain.repository.BuildEventRepository
import com.vibecoding.android.domain.repository.ExportWriter
import com.vibecoding.android.domain.repository.GoalRepository
import com.vibecoding.android.domain.repository.InsightRepository
import com.vibecoding.android.domain.repository.MorningBriefPreferences
import com.vibecoding.android.domain.repository.NoteRepository
import com.vibecoding.android.domain.repository.ObjectiveRepository
import com.vibecoding.android.domain.repository.PendingMutationRepository
import com.vibecoding.android.domain.repository.ProjectRepository
import com.vibecoding.android.domain.repository.SessionRepository
import com.vibecoding.android.domain.repository.TelemetryRepository
import com.vibecoding.android.domain.util.MonotonicClock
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
    abstract fun bindTelemetryRepository(
        impl: TelemetryRepositoryImpl
    ): TelemetryRepository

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
    abstract fun bindProjectRepository(
        impl: ProjectRepositoryImpl
    ): ProjectRepository

    @Binds
    @Singleton
    abstract fun bindNoteRepository(
        impl: NoteRepositoryImpl
    ): NoteRepository

    @Binds
    @Singleton
    abstract fun bindObjectiveRepository(
        impl: ObjectiveRepositoryImpl
    ): ObjectiveRepository

    @Binds
    @Singleton
    abstract fun bindBlockerRepository(
        impl: BlockerRepositoryImpl
    ): BlockerRepository

    @Binds
    @Singleton
    abstract fun bindBuildEventRepository(
        impl: BuildEventRepositoryImpl
    ): BuildEventRepository

    @Binds
    @Singleton
    abstract fun bindExportWriter(
        impl: LocalFileExportWriter
    ): ExportWriter

    @Binds
    @Singleton
    abstract fun bindMonotonicClock(
        impl: SystemMonotonicClock
    ): MonotonicClock

    @Binds
    @Singleton
    abstract fun bindMorningBriefPreferences(
        impl: MorningBriefPreferencesImpl
    ): MorningBriefPreferences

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
