package com.minju.widgetbloom.core.domain.usecase

import com.minju.widgetbloom.core.domain.entity.Wallpaper
import com.minju.widgetbloom.core.domain.repository.WallpaperRepository
import javax.inject.Inject

/** 저장 → 적용 순서. 저장이 실패하면 적용하지 않는다. */
class ApplyWallpaperUseCase
@Inject
constructor(
    private val wallpaperRepository: WallpaperRepository
) {
    /** 고른 사진으로 배경화면을 바꾼다. */
    suspend fun fromPhoto(uri: String): Result<Wallpaper> = wallpaperRepository.readPhoto(uri).fold(
        onSuccess = { bytes -> saveAndApply(bytes, prompt = null) },
        onFailure = { Result.failure(it) }
    )

    /** 만든 이미지로 배경화면을 바꾼다. [prompt]는 위젯에 같이 보인다. */
    suspend operator fun invoke(bytes: ByteArray, prompt: String?): Result<Wallpaper> =
        saveAndApply(bytes, prompt)

    private suspend fun saveAndApply(bytes: ByteArray, prompt: String?): Result<Wallpaper> =
        wallpaperRepository.save(bytes, prompt).fold(
            onSuccess = { pending -> wallpaperRepository.apply(pending) },
            onFailure = { Result.failure(it) }
        )
}
