package com.minju.widgetbloom.core.data.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStoreFile
import com.minju.widgetbloom.core.data.repository.ImageGeneratorRepositoryImpl
import com.minju.widgetbloom.core.data.repository.WallpaperRepositoryImpl
import com.minju.widgetbloom.core.domain.repository.ImageGeneratorRepository
import com.minju.widgetbloom.core.domain.repository.WallpaperRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal abstract class DataModule {
    @Binds
    abstract fun bindWallpaperRepository(impl: WallpaperRepositoryImpl): WallpaperRepository

    @Binds
    abstract fun bindImageGeneratorRepository(
        impl: ImageGeneratorRepositoryImpl
    ): ImageGeneratorRepository

    companion object {
        @Provides
        @Singleton
        fun provideDataStore(@ApplicationContext context: Context): DataStore<Preferences> =
            PreferenceDataStoreFactory.create { context.preferencesDataStoreFile("widgetbloom") }
    }
}
