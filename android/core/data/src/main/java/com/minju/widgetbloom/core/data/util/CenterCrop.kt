package com.minju.widgetbloom.core.data.util

/** 9:16으로 자른 폭이 [targetWidth] 아래로 내려가지 않는 가장 큰 2의 거듭제곱 inSampleSize. */
internal fun sampleSizeFor(cropWidth: Int, targetWidth: Int): Int {
    var sample = 1
    while (cropWidth / (sample * 2) >= targetWidth) sample *= 2
    return sample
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
