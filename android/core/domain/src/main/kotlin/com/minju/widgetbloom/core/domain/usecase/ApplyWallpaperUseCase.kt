package com.minju.widgetbloom.core.domain.usecase

import com.minju.widgetbloom.core.domain.entity.Wallpaper
import com.minju.widgetbloom.core.domain.repository.WallpaperRepository
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException

/** 저장 → 적용 순서. 저장이 실패하면 적용하지 않는다. */
class ApplyWallpaperUseCase
@Inject
constructor(private val repository: WallpaperRepository) {
    suspend fun fromPhoto(uri: String): Result<Wallpaper> = runSuspendCatching {
        val bytes = repository.readPhoto(uri)
        saveAndApply(bytes, prompt = null)
    }

    suspend operator fun invoke(bytes: ByteArray, prompt: String?): Result<Wallpaper> =
        runSuspendCatching {
            saveAndApply(bytes, prompt)
        }

    private suspend fun saveAndApply(bytes: ByteArray, prompt: String?): Wallpaper {
        val pending = repository.save(bytes, prompt)
        return repository.apply(pending)
    }
}

// runCatching은 코루틴 취소까지 삼키므로 취소는 다시 던진다
private inline fun <T> runSuspendCatching(block: () -> T): Result<T> = try {
    Result.success(block())
} catch (e: CancellationException) {
    throw e
} catch (e: Exception) {
    Result.failure(e)
}
