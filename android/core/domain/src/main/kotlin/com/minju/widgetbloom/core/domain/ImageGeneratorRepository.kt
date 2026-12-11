package com.minju.widgetbloom.core.domain

interface ImageGeneratorRepository {
    /** 한 줄 → 9:16 PNG 바이트. 실패하면 [ImageGenerationException]. */
    suspend fun generate(prompt: String): ByteArray
}

/** 화면에 각각 다른 안내 문구를 보여주기 위한 실패 종류. */
enum class ImageGenerationError {
    /** 400: 빈 문장, 60자 초과 */
    InvalidPrompt,

    /** 429: 기기당 하루 한도 초과 */
    DailyLimit,

    /** 응답 시간 초과 */
    Timeout,

    /** 502 등 서버·모델 오류 */
    Server,

    /** 서버에 연결하지 못함 (서버 꺼짐, 비행기 모드) */
    Network
}

class ImageGenerationException(val error: ImageGenerationError, cause: Throwable? = null) :
    Exception("이미지 생성 실패: $error", cause)
