package com.minju.widgetbloom.core.data.util.extension

import com.minju.widgetbloom.core.domain.entity.ImageGenerationError

/** 서버 HTTP 상태 코드를 생성 실패 종류로. */
internal fun Int.toImageGenerationError(): ImageGenerationError = when (this) {
    400 -> ImageGenerationError.InvalidPrompt
    429 -> ImageGenerationError.DailyLimit
    408, 504 -> ImageGenerationError.Timeout
    else -> ImageGenerationError.Server
}
