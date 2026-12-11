package com.minju.widgetbloom.feature.generate

// 필드는 001 기획서와 설계서가 승인된 뒤에 채운다.
data class GenerateState(val isLoading: Boolean = false)

sealed interface GenerateSideEffect
