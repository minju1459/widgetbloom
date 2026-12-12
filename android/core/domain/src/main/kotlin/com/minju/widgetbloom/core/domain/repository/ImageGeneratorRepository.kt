package com.minju.widgetbloom.core.domain.repository

import com.minju.widgetbloom.core.domain.entity.ImageGenerationException

interface ImageGeneratorRepository {
    /** 한 줄 → 9:16 PNG 바이트. 실패하면 [ImageGenerationException]. */
    suspend fun generate(prompt: String): ByteArray
}
