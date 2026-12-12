package com.minju.widgetbloom.core.network

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST

@Serializable
data class GenerateWallpaperRequest(val prompt: String, val deviceId: String)

interface WallpaperApi {
    /** 성공하면 본문이 image/png. 실패 코드(400·429·502)는 호출한 쪽이 나눈다. */
    @POST("api/v1/wallpapers")
    suspend fun generate(@Body request: GenerateWallpaperRequest): Response<ResponseBody>
}

fun createWallpaperApi(baseUrl: String, client: OkHttpClient): WallpaperApi = Retrofit.Builder()
    .baseUrl(baseUrl)
    .client(client)
    .addConverterFactory(Json.asConverterFactory("application/json".toMediaType()))
    .build()
    .create(WallpaperApi::class.java)
