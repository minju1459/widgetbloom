package com.minju.widgetbloom.core.designsystem

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable

// 색·글꼴·간격 토큰은 민주의 Figma 변수에서 가져와 이 모듈에만 정의한다.
@Composable
fun WidgetbloomTheme(content: @Composable () -> Unit) {
    MaterialTheme(content = content)
}
