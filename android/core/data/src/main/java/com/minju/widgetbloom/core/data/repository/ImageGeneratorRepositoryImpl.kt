package com.minju.widgetbloom.core.data.repository

import com.minju.widgetbloom.core.data.datasource.DeviceDataSource
import com.minju.widgetbloom.core.data.datasource.WallpaperGeneratorDataSource
import com.minju.widgetbloom.core.data.util.extension.isPng
import com.minju.widgetbloom.core.data.util.extension.toImageGenerationError
import com.minju.widgetbloom.core.domain.entity.ImageGenerationError
import com.minju.widgetbloom.core.domain.entity.ImageGenerationException
import com.minju.widgetbloom.core.domain.repository.ImageGeneratorRepository
import com.minju.widgetbloom.core.domain.util.suspendRunCatching
import com.minju.widgetbloom.core.network.model.request.RequestGenerateWallpaperDto
import java.io.IOException
import java.io.InterruptedIOException
import javax.inject.Inject
import javax.inject.Singleton

/** 서버 응답을 PNG 바이트나 [ImageGenerationException]으로 바꿔 Result에 담는다. */
@Singleton
internal class ImageGeneratorRepositoryImpl
@Inject
constructor(
    private val wallpaperGeneratorDataSource: WallpaperGeneratorDataSource,
    private val deviceDataSource: DeviceDataSource
) : ImageGeneratorRepository {
    override suspend fun generate(prompt: String): Result<ByteArray> = suspendRunCatching {
        generateOrThrow(prompt)
    }

    private suspend fun generateOrThrow(prompt: String): ByteArray {
        val response = try {
            val request =
                RequestGenerateWallpaperDto(
                    prompt = prompt,
                    deviceId = deviceDataSource.getDeviceId()
                )
            wallpaperGeneratorDataSource.generateWallpaper(request)
        } catch (e: InterruptedIOException) {
            // OkHttp 시간 초과는 SocketTimeoutException(InterruptedIOException의 하위)
            throw ImageGenerationException(ImageGenerationError.Timeout, e)
        } catch (e: IOException) {
            throw ImageGenerationException(ImageGenerationError.Network, e)
        }
        if (!response.isSuccessful) {
            response.errorBody()?.close()
            throw ImageGenerationException(response.code().toImageGenerationError())
        }
        val bytes = try {
            response.body()?.use { it.bytes() }
        } catch (e: InterruptedIOException) {
            throw ImageGenerationException(ImageGenerationError.Timeout, e)
        } catch (e: IOException) {
            throw ImageGenerationException(ImageGenerationError.Network, e)
        }
        // 200인데 PNG가 아니면 미리보기가 조용히 비므로 여기서 서버 오류로 돌린다
        if (bytes == null ||
            !bytes.isPng()
        ) {
            throw ImageGenerationException(ImageGenerationError.Server)
        }
        return bytes
    }
}
