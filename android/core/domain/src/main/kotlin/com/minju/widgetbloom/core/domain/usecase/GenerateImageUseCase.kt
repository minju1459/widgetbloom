package com.minju.widgetbloom.core.domain.usecase

import com.minju.widgetbloom.core.domain.entity.ImageGenerationError
import com.minju.widgetbloom.core.domain.entity.ImageGenerationException
import com.minju.widgetbloom.core.domain.repository.ImageGeneratorRepository
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException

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
        return try {
            Result.success(repository.generate(text))
        } catch (e: CancellationException) {
            throw e
        } catch (e: ImageGenerationException) {
            Result.failure(e)
        } catch (e: Exception) {
            Result.failure(ImageGenerationException(ImageGenerationError.Server, e))
        }
    }

    companion object {
        const val MAX_PROMPT_LENGTH = 60

        fun isValidPrompt(prompt: String): Boolean {
            val text = prompt.trim()
            return text.isNotEmpty() && text.length <= MAX_PROMPT_LENGTH
        }
    }
}
