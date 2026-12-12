package com.minju.widgetbloom.core.domain.entity

/** 마지막으로 적용한 배경화면. [prompt]는 AI로 만든 경우에만 있다. */
data class Wallpaper(val filePath: String, val prompt: String?)
