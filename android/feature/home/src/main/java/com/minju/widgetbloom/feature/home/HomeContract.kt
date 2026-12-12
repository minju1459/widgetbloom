package com.minju.widgetbloom.feature.home

import com.minju.widgetbloom.core.domain.entity.ImageGenerationError
import com.minju.widgetbloom.core.domain.usecase.GenerateImageUseCase

data class HomeState(
    val preview: PreviewImage? = null,
    val isApplying: Boolean = false,
    val error: HomeError? = null,
    // 001 B: AI로 만들기
    val isPromptOpen: Boolean = false,
    val prompt: String = "",
    val isGenerating: Boolean = false,
    val generateError: ImageGenerationError? = null
) {
    val isBusy: Boolean get() = isApplying || isGenerating
    val canApply: Boolean get() = preview != null && !isBusy

    // 하루 한도를 다 쓰면 오늘은 다시 눌러도 같은 결과라 막는다
    val canGenerate: Boolean
        get() = GenerateImageUseCase.isValidPrompt(prompt) && !isBusy &&
            generateError != ImageGenerationError.DailyLimit

    // 같은 문장으로 다시 눌러서 나아질 수 있는 오류만 "다시 시도"로 보여 준다
    val isRetryable: Boolean
        get() = generateError == ImageGenerationError.Timeout ||
            generateError == ImageGenerationError.Server ||
            generateError == ImageGenerationError.Network

    val isPromptTooLong: Boolean get() = prompt.trim().length >
        GenerateImageUseCase.MAX_PROMPT_LENGTH
}

/** 미리보기에 띄운 이미지. 사진은 Uri, AI 생성은 서버가 준 PNG 바이트와 입력한 문장. */
sealed interface PreviewImage {
    data class Photo(val uri: String) : PreviewImage

    class Generated(val bytes: ByteArray, val prompt: String) : PreviewImage {
        override fun equals(other: Any?): Boolean =
            other is Generated && prompt == other.prompt && bytes.contentEquals(other.bytes)

        override fun hashCode(): Int = 31 * prompt.hashCode() + bytes.contentHashCode()

        override fun toString(): String = "Generated(${bytes.size} bytes, prompt=$prompt)"
    }
}

enum class HomeError { ApplyFailed }

sealed interface HomeSideEffect {
    data object OpenPhotoPicker : HomeSideEffect

    data object Applied : HomeSideEffect
}
