package com.minju.widgetbloom.core.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.minju.widgetbloom.core.domain.entity.ImageGenerationError
import com.minju.widgetbloom.core.domain.entity.ImageGenerationException
import com.minju.widgetbloom.core.domain.repository.ImageGeneratorRepository
import com.minju.widgetbloom.core.network.model.request.RequestGenerateWallpaperDto
import com.minju.widgetbloom.core.network.service.WallpaperService
import java.io.IOException
import java.io.InterruptedIOException
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.first

@Singleton
internal class ImageGeneratorRepositoryImpl
@Inject
constructor(
    private val wallpaperService: WallpaperService,
    private val dataStore: DataStore<Preferences>
) : ImageGeneratorRepository {
    override suspend fun generate(prompt: String): ByteArray {
        val response = try {
            wallpaperService.generateWallpaper(
                RequestGenerateWallpaperDto(prompt = prompt, deviceId = deviceId())
            )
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

    /** 처음 쓸 때 UUID를 만들어 DataStore에 두고, 이후에는 같은 값을 쓴다. 서버가 기기당 하루 한도를 센다. */
    private suspend fun deviceId(): String {
        dataStore.data.first()[KEY_DEVICE_ID]?.let { return it }
        var id = ""
        dataStore.edit { prefs ->
            id =
                prefs[KEY_DEVICE_ID]
                    ?: UUID.randomUUID().toString().also { prefs[KEY_DEVICE_ID] = it }
        }
        return id
    }

    private companion object {
        val PNG_MAGIC = byteArrayOf(0x89.toByte(), 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A)

        fun ByteArray.isPng(): Boolean =
            size >= PNG_MAGIC.size && PNG_MAGIC.indices.all { this[it] == PNG_MAGIC[it] }

        val KEY_DEVICE_ID = stringPreferencesKey("device_id")

        fun errorFor(code: Int): ImageGenerationError = when (code) {
            400 -> ImageGenerationError.InvalidPrompt
            429 -> ImageGenerationError.DailyLimit
            408, 504 -> ImageGenerationError.Timeout
            else -> ImageGenerationError.Server
        }
    }
}
