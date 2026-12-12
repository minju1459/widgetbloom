package com.minju.widgetbloom.feature.home

/** [previewUri]는 사진 선택기가 준 content Uri. AI 생성 입력·로딩은 001 B에서 더한다. */
data class HomeState(
    val previewUri: String? = null,
    val isApplying: Boolean = false,
    val error: HomeError? = null
) {
    val canApply: Boolean get() = previewUri != null && !isApplying
}

enum class HomeError { ApplyFailed }

sealed interface HomeSideEffect {
    data object OpenPhotoPicker : HomeSideEffect

    data object Applied : HomeSideEffect
}
