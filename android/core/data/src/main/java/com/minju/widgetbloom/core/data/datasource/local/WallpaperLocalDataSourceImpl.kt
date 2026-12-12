package com.minju.widgetbloom.core.data.datasource.local

import android.annotation.SuppressLint
import android.app.WallpaperManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.minju.widgetbloom.core.data.datasource.WallpaperLocalDataSource
import com.minju.widgetbloom.core.data.util.centerCrop9by16
import com.minju.widgetbloom.core.data.util.extension.exifDegrees
import com.minju.widgetbloom.core.data.util.extension.readAtMost
import com.minju.widgetbloom.core.data.util.extension.rotate
import com.minju.widgetbloom.core.data.util.sampleSizeFor
import com.minju.widgetbloom.core.domain.entity.Wallpaper
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

/** 사진 읽기, 9:16 저장, 기기 배경화면 설정을 맡는다. */
@Singleton
internal class WallpaperLocalDataSourceImpl
@Inject
constructor(
    @ApplicationContext private val context: Context,
    private val dataStore: DataStore<Preferences>
) : WallpaperLocalDataSource {
    private val dir: File get() = File(context.filesDir, "wallpaper")
    private val latestFile: File get() = File(dir, "latest.png")
    private val pendingFile: File get() = File(dir, "pending.png")

    override suspend fun readPhoto(uri: String): ByteArray = withContext(Dispatchers.IO) {
        val resolver = context.contentResolver
        val parsed = Uri.parse(uri)
        // 너무 큰 파일은 통째로 읽다가 메모리가 모자랄 수 있어서 먼저 막는다
        val size =
            runCatching {
                resolver.openAssetFileDescriptor(parsed, "r")?.use { it.length }
            }.getOrNull()
                ?: -1L
        if (size > MAX_PHOTO_BYTES) throw IOException("사진이 너무 큼: $size bytes")
        try {
            resolver.openInputStream(parsed)?.use { it.readAtMost(MAX_PHOTO_BYTES) }
                ?: throw IOException("사진을 열 수 없음: $uri")
        } catch (e: OutOfMemoryError) {
            throw IOException("사진을 읽다가 메모리 부족", e)
        }
    }

    override suspend fun savePending(bytes: ByteArray, prompt: String?): Wallpaper =
        withContext(Dispatchers.IO) {
            val bitmap = try {
                decodeCropped9by16(bytes)
            } catch (e: OutOfMemoryError) {
                throw IOException("이미지를 줄이다가 메모리 부족", e)
            }
            dir.mkdirs()
            val target = pendingFile
            try {
                target.outputStream().use { out ->
                    if (!bitmap.compress(
                            Bitmap.CompressFormat.PNG,
                            100,
                            out
                        )
                    ) {
                        throw IOException("PNG 저장 실패")
                    }
                }
            } finally {
                bitmap.recycle()
            }
            Wallpaper(filePath = target.absolutePath, prompt = prompt)
        }

    override fun latest(): Flow<Wallpaper?> = dataStore.data.map { prefs ->
        val path = prefs[KEY_PATH] ?: return@map null
        Wallpaper(filePath = path, prompt = prefs[KEY_PROMPT])
    }

    // SET_WALLPAPER는 app Manifest에 있다. ManifestPermissionTest가 병합된 Manifest에서 확인한다
    @SuppressLint("MissingPermission")
    override suspend fun setWallpaper(wallpaper: Wallpaper): Wallpaper =
        withContext(Dispatchers.IO) {
            val source = File(wallpaper.filePath)
            source.inputStream().use { input ->
                WallpaperManager.getInstance(context)
                    .setStream(
                        input,
                        null,
                        true,
                        WallpaperManager.FLAG_SYSTEM or WallpaperManager.FLAG_LOCK
                    )
            }
            // 배경화면이 바뀐 뒤에는 취소되더라도 latest와 DataStore를 끝까지 맞춘다
            withContext(NonCancellable) {
                val target = latestFile
                if (source != target && !source.renameTo(target)) throw IOException("파일 교체 실패")
                dataStore.edit { prefs ->
                    prefs[KEY_PATH] = target.absolutePath
                    // 경로가 같아도 값이 바뀌어야 latest()를 보는 위젯이 다시 그린다
                    prefs[KEY_APPLIED_AT] = System.currentTimeMillis()
                    val prompt = wallpaper.prompt
                    if (prompt == null) prefs.remove(KEY_PROMPT) else prefs[KEY_PROMPT] = prompt
                }
                Wallpaper(filePath = target.absolutePath, prompt = wallpaper.prompt)
            }
        }

    /** 큰 사진은 줄여서 읽고, EXIF 회전을 반영한 뒤 9:16 가운데를 잘라 최대 1080x1920으로 만든다. */
    private fun decodeCropped9by16(bytes: ByteArray): Bitmap {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) throw IOException("이미지를 읽을 수 없음")

        val degrees = bytes.exifDegrees()
        val swapped = degrees == 90f || degrees == 270f
        val fullCrop = centerCrop9by16(
            if (swapped) bounds.outHeight else bounds.outWidth,
            if (swapped) bounds.outWidth else bounds.outHeight
        )
        val decoded = BitmapFactory.decodeByteArray(
            bytes,
            0,
            bytes.size,
            BitmapFactory.Options().apply {
                inSampleSize = sampleSizeFor(fullCrop.width, MAX_WIDTH)
            }
        ) ?: throw IOException("이미지를 읽을 수 없음")

        val rotated = decoded.rotate(degrees)
        val crop = centerCrop9by16(rotated.width, rotated.height)
        val scale = minOf(1f, MAX_WIDTH.toFloat() / crop.width)
        val matrix = Matrix().apply { setScale(scale, scale) }
        val result = Bitmap.createBitmap(
            rotated,
            crop.x,
            crop.y,
            crop.width,
            crop.height,
            matrix,
            true
        )
        if (result !== rotated) rotated.recycle()
        return result
    }

    private companion object {
        const val MAX_WIDTH = 1080
        const val MAX_PHOTO_BYTES = 50L * 1024 * 1024
        val KEY_PATH = stringPreferencesKey("wallpaper_path")
        val KEY_PROMPT = stringPreferencesKey("wallpaper_prompt")
        val KEY_APPLIED_AT = longPreferencesKey("wallpaper_applied_at")
    }
}
