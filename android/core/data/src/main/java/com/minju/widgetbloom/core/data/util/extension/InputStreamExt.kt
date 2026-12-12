package com.minju.widgetbloom.core.data.util.extension

import java.io.ByteArrayOutputStream
import java.io.IOException
import java.io.InputStream

/** 길이를 모르는 스트림도 [limit]를 넘으면 바로 멈춘다. */
internal fun InputStream.readAtMost(limit: Long): ByteArray {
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
