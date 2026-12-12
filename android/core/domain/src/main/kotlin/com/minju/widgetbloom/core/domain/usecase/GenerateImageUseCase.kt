package com.minju.widgetbloom.core.domain.usecase

import com.minju.widgetbloom.core.domain.entity.ImageGenerationError
import com.minju.widgetbloom.core.domain.entity.ImageGenerationException
import com.minju.widgetbloom.core.domain.repository.ImageGeneratorRepository
import javax.inject.Inject

/** 한 줄 → 이미지 바이트. 실패는 [ImageGenerationException]으로 담아 돌려준다. */
class GenerateImageUseCase
@Inject
constructor(private val repository: ImageGeneratorRepository) {
    suspend operator fun invoke(prompt: String): Result<ByteArray> {
        val text = prompt.trim()
        val invalid = !isValidPrompt(text)
        if (invalid) {
            return Result.failure(
                ImageGenerationException(ImageGenerationError.InvalidPrompt)
            )
        }
        // 모르는 실패도 화면에서 문구를 고를 수 있게 서버 오류로 묶는다
        return repository.generate(text).fold(
            onSuccess = { Result.success(it) },
            onFailure = { e ->
                Result.failure(
                    e as? ImageGenerationException
                        ?: ImageGenerationException(ImageGenerationError.Server, e)
                )
            }
        )
    }

    companion object {
        const val MAX_PROMPT_LENGTH = 60

        fun isValidPrompt(prompt: String): Boolean {
            val text = prompt.trim()
            return text.isNotEmpty() && text.length <= MAX_PROMPT_LENGTH
        }
    }
}
