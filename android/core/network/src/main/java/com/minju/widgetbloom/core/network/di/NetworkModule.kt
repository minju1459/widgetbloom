package com.minju.widgetbloom.core.network.di

import com.minju.widgetbloom.core.network.WallpaperApi
import com.minju.widgetbloom.core.network.createWallpaperApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import java.util.concurrent.TimeUnit
import javax.inject.Singleton
import okhttp3.OkHttpClient

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    // 실기기·에뮬레이터는 adb reverse tcp:8080 tcp:8080으로 노트북 서버에 붙는다
    private const val BASE_URL = "http://localhost:8080/"
    private const val TIMEOUT_SECONDS = 40L

    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient = OkHttpClient.Builder()
        .callTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .readTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .build()

    @Provides
    @Singleton
    fun provideWallpaperApi(client: OkHttpClient): WallpaperApi =
        createWallpaperApi(BASE_URL, client)
}
