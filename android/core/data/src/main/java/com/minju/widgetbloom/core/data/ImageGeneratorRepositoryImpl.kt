package com.minju.widgetbloom.core.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.minju.widgetbloom.core.domain.ImageGenerationError
import com.minju.widgetbloom.core.domain.ImageGenerationException
import com.minju.widgetbloom.core.domain.ImageGeneratorRepository
import com.minju.widgetbloom.core.network.GenerateWallpaperRequest
import com.minju.widgetbloom.core.network.WallpaperApi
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
    private val api: WallpaperApi,
    private val dataStore: DataStore<Preferences>
) : ImageGeneratorRepository {
    override suspend fun generate(prompt: String): ByteArray {
        val response = try {
            api.generate(GenerateWallpaperRequest(prompt = prompt, deviceId = deviceId()))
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
        return try {
            response.body()?.use { it.bytes() }
                ?: throw ImageGenerationException(ImageGenerationError.Server)
        } catch (e: InterruptedIOException) {
            throw ImageGenerationException(ImageGenerationError.Timeout, e)
        } catch (e: IOException) {
            throw ImageGenerationException(ImageGenerationError.Network, e)
        }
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
        val KEY_DEVICE_ID = stringPreferencesKey("device_id")

        fun errorFor(code: Int): ImageGenerationError = when (code) {
            400 -> ImageGenerationError.InvalidPrompt
            429 -> ImageGenerationError.DailyLimit
            408, 504 -> ImageGenerationError.Timeout
            else -> ImageGenerationError.Server
        }
    }
}
