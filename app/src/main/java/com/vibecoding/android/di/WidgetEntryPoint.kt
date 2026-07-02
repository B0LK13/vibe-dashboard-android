package com.vibecoding.android.di

import com.vibecoding.android.domain.repository.GoalRepository
import com.vibecoding.android.domain.repository.SessionRepository
import com.vibecoding.android.domain.usecase.GetFocusWidgetSnapshotUseCase
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/**
 * [GlanceAppWidget][androidx.glance.appwidget.GlanceAppWidget] is not a Hilt
 * Android entry point, so [FocusWidget][com.vibecoding.android.presentation.widget.FocusWidget]
 * resolves its dependencies via [dagger.hilt.android.EntryPointAccessors] against
 * this interface instead of constructor/field injection.
 */
@EntryPoint
@InstallIn(SingletonComponent::class)
interface FocusWidgetEntryPoint {
    fun sessionRepository(): SessionRepository
    fun goalRepository(): GoalRepository
    fun getFocusWidgetSnapshotUseCase(): GetFocusWidgetSnapshotUseCase
}
