package com.minju.widgetbloom.core.domain.repository

import com.minju.widgetbloom.core.domain.entity.Wallpaper
import kotlinx.coroutines.flow.Flow

interface WallpaperRepository {
    /** 사진 선택기가 준 content Uri를 읽는다. */
    suspend fun readPhoto(uri: String): ByteArray

    /** 9:16 가운데 잘라 적용 대기 이미지로 저장한다. [latest]는 아직 바뀌지 않는다. */
    suspend fun save(bytes: ByteArray, prompt: String?): Wallpaper

    fun latest(): Flow<Wallpaper?>

    /** 홈·잠금 화면 배경화면으로 적용한다. 성공해야 [latest]가 이 이미지로 바뀐다 (기기에는 1장만 남음). 옮겨진 최종 경로를 돌려준다. */
    suspend fun apply(wallpaper: Wallpaper): Wallpaper
}
