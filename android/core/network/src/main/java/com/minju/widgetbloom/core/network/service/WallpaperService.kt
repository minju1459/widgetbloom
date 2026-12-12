package com.minju.widgetbloom.core.network.service

import com.minju.widgetbloom.core.network.model.request.RequestGenerateWallpaperDto
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

/** 배경화면 생성 서버 API. */
interface WallpaperService {
    /** 성공하면 본문이 image/png. 실패 코드(400·429·502)는 호출한 쪽이 나눈다. */
    @POST("api/v1/wallpapers")
    suspend fun generateWallpaper(
        @Body request: RequestGenerateWallpaperDto
    ): Response<ResponseBody>
}
