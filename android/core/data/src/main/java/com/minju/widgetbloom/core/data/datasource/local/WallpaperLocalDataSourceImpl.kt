package com.minju.widgetbloom.core.data.datasource.local

import android.annotation.SuppressLint
import android.app.WallpaperManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.minju.widgetbloom.core.data.datasource.WallpaperLocalDataSource
import com.minju.widgetbloom.core.domain.entity.Wallpaper
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.IOException
import java.io.InputStream
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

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

        val degrees = exifDegrees(bytes)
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

        val rotated = rotate(decoded, degrees)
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

    private fun exifDegrees(bytes: ByteArray): Float = runCatching {
        when (
            ExifInterface(
                bytes.inputStream()
            ).getAttributeInt(ExifInterface.TAG_ORIENTATION, 0)
        ) {
            ExifInterface.ORIENTATION_ROTATE_90 -> 90f
            ExifInterface.ORIENTATION_ROTATE_180 -> 180f
            ExifInterface.ORIENTATION_ROTATE_270 -> 270f
            else -> 0f
        }
    }.getOrDefault(0f)

    private fun rotate(bitmap: Bitmap, degrees: Float): Bitmap {
        if (degrees == 0f) return bitmap
        val matrix = Matrix().apply { postRotate(degrees) }
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
            .also { if (it !== bitmap) bitmap.recycle() }
    }
    private companion object {
        const val MAX_WIDTH = 1080
        const val MAX_PHOTO_BYTES = 50L * 1024 * 1024
        val KEY_PATH = stringPreferencesKey("wallpaper_path")
        val KEY_PROMPT = stringPreferencesKey("wallpaper_prompt")
        val KEY_APPLIED_AT = longPreferencesKey("wallpaper_applied_at")
    }
}

/** 9:16으로 자른 폭이 [targetWidth] 아래로 내려가지 않는 가장 큰 2의 거듭제곱 inSampleSize. */
internal fun sampleSizeFor(cropWidth: Int, targetWidth: Int): Int {
    var sample = 1
    while (cropWidth / (sample * 2) >= targetWidth) sample *= 2
    return sample
}

/** 길이를 모르는 스트림도 [limit]를 넘으면 바로 멈춘다. */
private fun InputStream.readAtMost(limit: Long): ByteArray {
    val out = ByteArrayOutputStream()
    val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
    var total = 0L
    while (true) {
        val read = read(buffer)
        if (read < 0) break
        total += read
        if (total > limit) throw IOException("사진이 너무 큼: $limit bytes 초과")
        out.write(buffer, 0, read)
    }
    return out.toByteArray()
}

internal data class CropRect(val x: Int, val y: Int, val width: Int, val height: Int)

/** 가운데 기준으로 9:16 영역을 구한다. 남는 쪽(가로 또는 세로)을 양쪽에서 똑같이 자른다. */
internal fun centerCrop9by16(width: Int, height: Int): CropRect {
    require(width > 0 && height > 0) { "이미지 크기가 0: ${width}x$height" }
    return if (width.toLong() * 16 > height.toLong() * 9) {
        val cropWidth = (height.toLong() * 9 / 16).toInt()
        CropRect(x = (width - cropWidth) / 2, y = 0, width = cropWidth, height = height)
    } else {
        val cropHeight = (width.toLong() * 16 / 9).toInt()
        CropRect(x = 0, y = (height - cropHeight) / 2, width = width, height = cropHeight)
    }
}
