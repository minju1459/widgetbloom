package com.minju.widgetbloom.core.network.model.request

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** 한 줄 문장으로 배경화면을 만들어 달라는 요청. */
@Serializable
data class RequestGenerateWallpaperDto(
    @SerialName("prompt") val prompt: String,
    @SerialName("deviceId") val deviceId: String
)
