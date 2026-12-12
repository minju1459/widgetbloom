package com.minju.widgetbloom.core.data.datasource

import com.minju.widgetbloom.core.network.model.request.RequestGenerateWallpaperDto
import okhttp3.ResponseBody
import retrofit2.Response

/** 배경화면 생성 서버. */
internal interface WallpaperGeneratorDataSource {
    suspend fun generateWallpaper(request: RequestGenerateWallpaperDto): Response<ResponseBody>
}
