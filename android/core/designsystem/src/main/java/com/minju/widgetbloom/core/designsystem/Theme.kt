package com.minju.widgetbloom.core.designsystem

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

// 색·글꼴·간격 토큰은 민주의 Figma 변수에서 가져와 이 모듈에만 정의한다.
@Composable
fun WidgetbloomTheme(content: @Composable () -> Unit) {
    MaterialTheme(content = content)
}

/** Figma 변수가 생기기 전 임시 간격 값. Figma 연결 때 바꾼다. */
object Spacing {
    val small = 8.dp
    val medium = 16.dp
    val large = 24.dp
}
