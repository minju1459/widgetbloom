package com.minju.widgetbloom.feature.widget.di

import com.minju.widgetbloom.core.domain.repository.WallpaperRepository
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/** Glance 위젯은 Hilt 주입을 못 받아서 EntryPoint로 꺼낸다. */
@EntryPoint
@InstallIn(SingletonComponent::class)
internal interface BloomWidgetEntryPoint {
    fun wallpaperRepository(): WallpaperRepository
}
