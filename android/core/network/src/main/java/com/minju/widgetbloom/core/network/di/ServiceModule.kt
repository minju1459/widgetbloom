package com.minju.widgetbloom.core.network.di

import com.minju.widgetbloom.core.network.service.WallpaperService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import retrofit2.Retrofit

/** Retrofit 서비스. */
@Module
@InstallIn(SingletonComponent::class)
object ServiceModule {
    @Provides
    @Singleton
    fun provideWallpaperService(retrofit: Retrofit): WallpaperService =
        retrofit.create(WallpaperService::class.java)
}
