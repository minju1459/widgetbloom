package com.minju.widgetbloom.core.data.util.extension

import android.media.ExifInterface

private val PNG_MAGIC = byteArrayOf(0x89.toByte(), 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A)

/** PNG 파일 시그니처로 시작하는지. */
internal fun ByteArray.isPng(): Boolean =
    size >= PNG_MAGIC.size && PNG_MAGIC.indices.all { this[it] == PNG_MAGIC[it] }

/** EXIF 방향 값을 회전 각도로. 읽지 못하면 0. */
internal fun ByteArray.exifDegrees(): Float = runCatching {
    when (
        ExifInterface(
            inputStream()
        ).getAttributeInt(ExifInterface.TAG_ORIENTATION, 0)
    ) {
        ExifInterface.ORIENTATION_ROTATE_90 -> 90f
        ExifInterface.ORIENTATION_ROTATE_180 -> 180f
        ExifInterface.ORIENTATION_ROTATE_270 -> 270f
        else -> 0f
    }
}.getOrDefault(0f)
