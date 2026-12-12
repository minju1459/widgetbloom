package com.minju.widgetbloom.core.data.repository

import com.minju.widgetbloom.core.data.datasource.DeviceDataSource
import com.minju.widgetbloom.core.data.datasource.WallpaperGeneratorDataSource
import com.minju.widgetbloom.core.domain.entity.ImageGenerationError
import com.minju.widgetbloom.core.domain.entity.ImageGenerationException
import com.minju.widgetbloom.core.domain.repository.ImageGeneratorRepository
import com.minju.widgetbloom.core.domain.util.suspendRunCatching
import com.minju.widgetbloom.core.network.model.request.RequestGenerateWallpaperDto
import java.io.IOException
import java.io.InterruptedIOException
import javax.inject.Inject
import javax.inject.Singleton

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
            throw ImageGenerationException(errorFor(response.code()))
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

    private companion object {
        val PNG_MAGIC = byteArrayOf(0x89.toByte(), 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A)

        fun ByteArray.isPng(): Boolean =
            size >= PNG_MAGIC.size && PNG_MAGIC.indices.all { this[it] == PNG_MAGIC[it] }

        fun errorFor(code: Int): ImageGenerationError = when (code) {
            400 -> ImageGenerationError.InvalidPrompt
            429 -> ImageGenerationError.DailyLimit
            408, 504 -> ImageGenerationError.Timeout
            else -> ImageGenerationError.Server
        }
    }
}
