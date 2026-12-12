package com.minju.widgetbloom.core.data.datasource.remote

import com.minju.widgetbloom.core.data.datasource.WallpaperGeneratorDataSource
import com.minju.widgetbloom.core.network.model.request.RequestGenerateWallpaperDto
import com.minju.widgetbloom.core.network.service.WallpaperService
import javax.inject.Inject

/** 서버 배경화면 생성 API를 부른다. */
internal class WallpaperGeneratorDataSourceImpl
@Inject
constructor(
    private val wallpaperService: WallpaperService
) : WallpaperGeneratorDataSource {
    override suspend fun generateWallpaper(request: RequestGenerateWallpaperDto) =
        wallpaperService.generateWallpaper(request)
}
