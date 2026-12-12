package com.minju.widgetbloom.core.data.repository

import com.minju.widgetbloom.core.data.datasource.WallpaperLocalDataSource
import com.minju.widgetbloom.core.domain.entity.Wallpaper
import com.minju.widgetbloom.core.domain.repository.WallpaperRepository
import com.minju.widgetbloom.core.domain.util.suspendRunCatching
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow

/** 로컬 DataSource 호출을 Result로 감싼다. */
@Singleton
internal class WallpaperRepositoryImpl
@Inject
constructor(
    private val wallpaperLocalDataSource: WallpaperLocalDataSource
) : WallpaperRepository {
    override suspend fun readPhoto(uri: String): Result<ByteArray> = suspendRunCatching {
        wallpaperLocalDataSource.readPhoto(uri)
    }

    override suspend fun save(bytes: ByteArray, prompt: String?): Result<Wallpaper> =
        suspendRunCatching {
            wallpaperLocalDataSource.savePending(bytes, prompt)
        }

    override fun latest(): Flow<Wallpaper?> = wallpaperLocalDataSource.latest()

    override suspend fun apply(wallpaper: Wallpaper): Result<Wallpaper> = suspendRunCatching {
        wallpaperLocalDataSource.setWallpaper(wallpaper)
    }
}
