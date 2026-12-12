package com.minju.widgetbloom.feature.home.contract

import androidx.compose.runtime.Immutable
import com.minju.widgetbloom.core.domain.entity.ImageGenerationError
import com.minju.widgetbloom.core.domain.usecase.GenerateImageUseCase
import com.minju.widgetbloom.feature.home.model.HomeError
import com.minju.widgetbloom.feature.home.model.PreviewImage

/** 홈 화면 상태. */
@Immutable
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

/** 한 번만 처리할 일. */
sealed interface HomeSideEffect {
    data object OpenPhotoPicker : HomeSideEffect

    data object Applied : HomeSideEffect
}
