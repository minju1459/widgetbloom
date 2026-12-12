package com.minju.widgetbloom.feature.home.viewmodel

import androidx.lifecycle.ViewModel
import com.minju.widgetbloom.core.domain.entity.ImageGenerationError
import com.minju.widgetbloom.core.domain.entity.ImageGenerationException
import com.minju.widgetbloom.core.domain.usecase.ApplyWallpaperUseCase
import com.minju.widgetbloom.core.domain.usecase.GenerateImageUseCase
import com.minju.widgetbloom.feature.home.contract.HomeSideEffect
import com.minju.widgetbloom.feature.home.contract.HomeState
import com.minju.widgetbloom.feature.home.model.HomeError
import com.minju.widgetbloom.feature.home.model.PreviewImage
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import org.orbitmvi.orbit.ContainerHost
import org.orbitmvi.orbit.viewmodel.container

/** 사진 고르기·AI 생성 → 미리보기 → 적용 흐름. */
@HiltViewModel
class HomeViewModel
@Inject
constructor(
    private val applyWallpaper: ApplyWallpaperUseCase,
    private val generateImage: GenerateImageUseCase
) : ViewModel(),
    ContainerHost<HomeState, HomeSideEffect> {
    override val container = container<HomeState, HomeSideEffect>(HomeState())

    /** 사진 고르기를 누름. */
    fun onPickPhotoClick() = intent {
        postSideEffect(HomeSideEffect.OpenPhotoPicker)
    }

    /** 고른 사진을 미리보기에 띄움. 취소면 그대로. */
    fun onPhotoPicked(uri: String?) = intent {
        if (uri == null) return@intent
        reduce { state.copy(preview = PreviewImage.Photo(uri), error = null, generateError = null) }
    }

    /** AI 입력창을 엶. */
    fun onAiClick() = intent {
        reduce { state.copy(isPromptOpen = true) }
    }

    /** 문장이 바뀌면 이전 생성 오류를 지움. */
    fun onPromptChange(text: String) = intent {
        // 문장을 고치면 이전 생성 에러는 지운다. 하루 한도로 막힌 만들기도 다시 눌러 볼 수 있다
        reduce { state.copy(prompt = text, generateError = null) }
    }

    /** "만들기"와 "다시 시도"가 같이 쓴다. */
    fun onGenerateClick() = intent {
        // 두 번 눌러도 한 번만 만들도록 확인과 상태 변경을 reduce 안에서 한 번에 한다
        var prompt: String? = null
        reduce {
            if (!state.canGenerate) return@reduce state
            prompt = state.prompt.trim()
            state.copy(isGenerating = true, generateError = null)
        }
        val text = prompt ?: return@intent
        generateImage(text)
            .onSuccess { bytes ->
                reduce {
                    state.copy(
                        isGenerating = false,
                        preview = PreviewImage.Generated(bytes, text),
                        error = null
                    )
                }
            }
            .onFailure { e ->
                val error = (e as? ImageGenerationException)?.error ?: ImageGenerationError.Server
                reduce { state.copy(isGenerating = false, generateError = error) }
            }
    }

    /** 미리보기 이미지를 배경화면과 위젯에 적용. */
    fun onApplyClick() = intent {
        // 빠르게 두 번 눌러도 한 번만 적용되도록 확인과 상태 변경을 reduce 안에서 한 번에 한다
        var target: PreviewImage? = null
        reduce {
            if (!state.canApply) return@reduce state
            target = state.preview
            state.copy(isApplying = true, error = null)
        }
        val result = when (val preview = target ?: return@intent) {
            is PreviewImage.Photo -> applyWallpaper.fromPhoto(preview.uri)
            is PreviewImage.Generated -> applyWallpaper(preview.bytes, preview.prompt)
        }
        result
            .onSuccess {
                reduce { state.copy(isApplying = false) }
                postSideEffect(HomeSideEffect.Applied)
            }
            .onFailure {
                reduce { state.copy(isApplying = false, error = HomeError.ApplyFailed) }
            }
    }
}
