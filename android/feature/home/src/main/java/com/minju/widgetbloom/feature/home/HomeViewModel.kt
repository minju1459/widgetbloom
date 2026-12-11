package com.minju.widgetbloom.feature.home

import androidx.lifecycle.ViewModel
import com.minju.widgetbloom.core.domain.ApplyWallpaperUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import org.orbitmvi.orbit.ContainerHost
import org.orbitmvi.orbit.viewmodel.container

@HiltViewModel
class HomeViewModel
@Inject
constructor(private val applyWallpaper: ApplyWallpaperUseCase) :
    ViewModel(),
    ContainerHost<HomeState, HomeSideEffect> {
    override val container = container<HomeState, HomeSideEffect>(HomeState())

    fun onPickPhotoClick() = intent {
        postSideEffect(HomeSideEffect.OpenPhotoPicker)
    }

    fun onPhotoPicked(uri: String?) = intent {
        if (uri == null) return@intent
        reduce { state.copy(previewUri = uri, error = null) }
    }

    fun onApplyClick() = intent {
        // 빠르게 두 번 눌러도 한 번만 적용되도록 확인과 상태 변경을 reduce 안에서 한 번에 한다
        var uri: String? = null
        reduce {
            if (!state.canApply) return@reduce state
            uri = state.previewUri
            state.copy(isApplying = true, error = null)
        }
        val target = uri ?: return@intent
        applyWallpaper.fromPhoto(target)
            .onSuccess {
                reduce { state.copy(isApplying = false) }
                postSideEffect(HomeSideEffect.Applied)
            }
            .onFailure {
                reduce { state.copy(isApplying = false, error = HomeError.ApplyFailed) }
            }
    }
}
