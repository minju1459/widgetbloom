package com.minju.widgetbloom.feature.widget.util.extension

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import java.io.File

/** 긴 변이 [maxSide]를 넘지 않게 줄여 읽는다. 파일이 없거나 읽지 못하면 null. */
internal fun File.decodeScaledBitmap(maxSide: Int): Bitmap? {
    val file = this
    if (!file.exists()) return null
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeFile(file.path, bounds)
    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
    val longSide = maxOf(bounds.outWidth, bounds.outHeight)
    // 2의 거듭제곱으로 MAX 이상까지만 줄여 읽고, 나머지는 정확히 MAX에 맞춘다
    var sample = 1
    while (longSide / (sample * 2) >= maxSide) sample *= 2
    return try {
        val decoded =
            BitmapFactory.decodeFile(
                file.path,
                BitmapFactory.Options().apply {
                    inSampleSize =
                        sample
                }
            )
                ?: return null
        val scale = maxSide.toFloat() / maxOf(decoded.width, decoded.height)
        if (scale >= 1f) return decoded
        Bitmap.createScaledBitmap(
            decoded,
            (decoded.width * scale).toInt(),
            (decoded.height * scale).toInt(),
            true
        )
            .also { if (it !== decoded) decoded.recycle() }
    } catch (e: OutOfMemoryError) {
        null
    }
}
