package com.minju.widgetbloom.core.data.di

import com.minju.widgetbloom.core.data.repository.ImageGeneratorRepositoryImpl
import com.minju.widgetbloom.core.data.repository.WallpaperRepositoryImpl
import com.minju.widgetbloom.core.domain.repository.ImageGeneratorRepository
import com.minju.widgetbloom.core.domain.repository.WallpaperRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/** Repository 구현을 domain 인터페이스로 내보낸다. */
@Module
@InstallIn(SingletonComponent::class)
internal object RepositoryModule {
    @Provides
    @Singleton
    fun provideWallpaperRepository(impl: WallpaperRepositoryImpl): WallpaperRepository = impl

    @Provides
    @Singleton
    fun provideImageGeneratorRepository(
        impl: ImageGeneratorRepositoryImpl
    ): ImageGeneratorRepository = impl
}
