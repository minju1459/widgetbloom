package com.minju.widgetbloom.server.wallpaper

/** 한 줄 → 9:16 PNG. 프로필마다 구현이 다르다 (fake: 리소스 이미지, real: Gemini). */
fun interface ImageGenerator {
    fun generate(prompt: String): ByteArray
}
