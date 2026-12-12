package com.minju.widgetbloom.core.data.di

import com.minju.widgetbloom.core.data.datasource.DeviceDataSource
import com.minju.widgetbloom.core.data.datasource.WallpaperGeneratorDataSource
import com.minju.widgetbloom.core.data.datasource.WallpaperLocalDataSource
import com.minju.widgetbloom.core.data.datasource.local.DeviceDataSourceImpl
import com.minju.widgetbloom.core.data.datasource.local.WallpaperLocalDataSourceImpl
import com.minju.widgetbloom.core.data.datasource.remote.WallpaperGeneratorDataSourceImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/** DataSource 구현을 인터페이스로 내보낸다. */
@Module
@InstallIn(SingletonComponent::class)
internal object DataSourceModule {
    @Provides
    @Singleton
    fun provideWallpaperLocalDataSource(
        impl: WallpaperLocalDataSourceImpl
    ): WallpaperLocalDataSource = impl

    @Provides
    @Singleton
    fun provideWallpaperGeneratorDataSource(
        impl: WallpaperGeneratorDataSourceImpl
    ): WallpaperGeneratorDataSource = impl

    @Provides
    @Singleton
    fun provideDeviceDataSource(impl: DeviceDataSourceImpl): DeviceDataSource = impl
}
