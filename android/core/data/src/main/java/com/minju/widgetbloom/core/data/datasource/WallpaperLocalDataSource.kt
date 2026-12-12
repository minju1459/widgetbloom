package com.minju.widgetbloom.core.data.datasource

import com.minju.widgetbloom.core.domain.entity.Wallpaper
import kotlinx.coroutines.flow.Flow

/** 기기 안의 사진·배경화면 파일과 마지막 배경화면 기록. 실패하면 예외를 던진다. */
internal interface WallpaperLocalDataSource {
    /** content Uri의 사진을 읽는다. 50MB를 넘으면 실패. */
    suspend fun readPhoto(uri: String): ByteArray

    /** 9:16 가운데 잘라 pending.png에 둔다. latest와 기록은 [setWallpaper]가 성공한 뒤에만 바뀐다. */
    suspend fun savePending(bytes: ByteArray, prompt: String?): Wallpaper

    fun latest(): Flow<Wallpaper?>

    /** 홈·잠금 배경화면을 바꾸고 latest.png와 기록을 맞춘다. */
    suspend fun setWallpaper(wallpaper: Wallpaper): Wallpaper
}
