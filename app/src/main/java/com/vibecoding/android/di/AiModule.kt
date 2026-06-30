package com.vibecoding.android.di

import com.vibecoding.android.data.ai.router.CloudAdapter
import com.vibecoding.android.data.ai.router.LocalRouterAnalytics
import com.vibecoding.android.data.ai.router.MlKitNanoAdapter
import com.vibecoding.android.data.ai.router.NanoAdapter
import com.vibecoding.android.data.ai.router.RouterAnalytics
import com.vibecoding.android.data.ai.router.StubCloudAdapter
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class AiModule {

    @Binds
    @Singleton
    abstract fun bindNanoAdapter(impl: MlKitNanoAdapter): NanoAdapter

    @Binds
    @Singleton
    abstract fun bindCloudAdapter(impl: StubCloudAdapter): CloudAdapter

    @Binds
    @Singleton
    abstract fun bindRouterAnalytics(impl: LocalRouterAnalytics): RouterAnalytics
}
