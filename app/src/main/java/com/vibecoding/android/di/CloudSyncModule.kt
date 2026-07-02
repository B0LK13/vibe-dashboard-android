package com.vibecoding.android.di

import com.vibecoding.android.data.local.preferences.CloudSyncPreferencesImpl
import com.vibecoding.android.data.sync.CloudTransport
import com.vibecoding.android.data.sync.HttpCloudTransport
import com.vibecoding.android.domain.repository.CloudSyncPreferences
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class CloudSyncModule {

    @Binds
    @Singleton
    abstract fun bindCloudSyncPreferences(
        impl: CloudSyncPreferencesImpl
    ): CloudSyncPreferences

    @Binds
    @Singleton
    abstract fun bindCloudTransport(
        impl: HttpCloudTransport
    ): CloudTransport
}
