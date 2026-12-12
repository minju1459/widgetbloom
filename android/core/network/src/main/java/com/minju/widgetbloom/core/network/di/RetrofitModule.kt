package com.minju.widgetbloom.core.network.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import java.util.concurrent.TimeUnit
import javax.inject.Singleton
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

/** OkHttp와 Retrofit. */
@Module
@InstallIn(SingletonComponent::class)
object RetrofitModule {
    // 실기기·에뮬레이터는 adb reverse tcp:8080 tcp:8080으로 노트북 서버에 붙는다
    private const val BASE_URL = "http://localhost:8080/"
    private const val TIMEOUT_SECONDS = 40L
    private const val CONTENT_TYPE_JSON = "application/json"

    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient = OkHttpClient.Builder()
        .callTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .readTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .build()

    @Provides
    @Singleton
    fun provideRetrofit(client: OkHttpClient): Retrofit = createRetrofit(BASE_URL, client)

    /** 테스트에서 MockWebServer 주소로 같은 설정을 만들 때도 쓴다. */
    fun createRetrofit(baseUrl: String, client: OkHttpClient): Retrofit = Retrofit.Builder()
        .baseUrl(baseUrl)
        .client(client)
        .addConverterFactory(Json.asConverterFactory(CONTENT_TYPE_JSON.toMediaType()))
        .build()
}
