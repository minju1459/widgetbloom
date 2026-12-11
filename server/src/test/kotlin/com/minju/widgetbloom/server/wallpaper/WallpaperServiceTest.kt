package com.minju.widgetbloom.server.wallpaper

import java.time.Clock
import java.time.ZoneId
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue
import org.junit.jupiter.api.Test

class WallpaperServiceTest {
    private val quota = DailyQuota(Clock.system(ZoneId.of("Asia/Seoul")), limit = 20)

    @Test
    fun `생성기가 실패하면 GenerationFailed이고 한도를 쓰지 않는다`() {
        val service = WallpaperService(ImageGenerator { error("모델 오류") }, quota)

        assertFailsWith<GenerationFailedException> { service.generate("고양이", "device-a") }
        // 실패한 1회는 한도에서 빠지므로 20번 모두 다시 쓸 수 있다
        repeat(20) { assertTrue(quota.tryAcquire("device-a")) }
    }

    @Test
    fun `성공하면 생성기의 바이트를 그대로 돌려준다`() {
        val service = WallpaperService(ImageGenerator { byteArrayOf(1, 2, 3) }, quota)

        assertEquals(listOf<Byte>(1, 2, 3), service.generate(" 고양이 ", "device-a").toList())
    }
}
