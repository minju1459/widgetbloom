package com.minju.widgetbloom.core.domain.repository

import com.minju.widgetbloom.core.domain.entity.ImageGenerationException

/** 한 줄 문장으로 이미지를 만든다. */
interface ImageGeneratorRepository {
    /** 한 줄 → 9:16 PNG 바이트. 실패는 [ImageGenerationException]으로 담긴다. */
    suspend fun generate(prompt: String): Result<ByteArray>
}
