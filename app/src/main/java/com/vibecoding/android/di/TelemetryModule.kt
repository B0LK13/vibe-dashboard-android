package com.vibecoding.android.di

import com.vibecoding.android.data.telemetry.TelemetryEventProcessor
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object TelemetryModule {

    @Provides
    @Singleton
    fun provideTelemetryEventProcessor(): TelemetryEventProcessor = TelemetryEventProcessor()
}
