package com.minju.widgetbloom.core.data.util.extension

import android.graphics.Bitmap
import android.graphics.Matrix

/** [degrees]만큼 돌린 새 Bitmap. 원본은 recycle한다. 0이면 그대로. */
internal fun Bitmap.rotate(degrees: Float): Bitmap {
    val bitmap = this
    if (degrees == 0f) return bitmap
    val matrix = Matrix().apply { postRotate(degrees) }
    return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
        .also { if (it !== bitmap) bitmap.recycle() }
}
