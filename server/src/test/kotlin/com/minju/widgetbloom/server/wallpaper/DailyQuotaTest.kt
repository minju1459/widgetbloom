package com.minju.widgetbloom.server.wallpaper

import java.time.Clock
import java.time.Instant
import java.time.ZoneId
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import org.junit.jupiter.api.Test

class DailyQuotaTest {
    private val seoul = ZoneId.of("Asia/Seoul")
    private var now = Instant.parse("2026-12-11T05:00:00Z")
    private val clock = object : Clock() {
        override fun getZone(): ZoneId = seoul

        override fun withZone(zone: ZoneId?): Clock = this

        override fun instant(): Instant = now
    }
    private val quota = DailyQuota(clock, limit = 20, globalLimit = 40)

    @Test
    fun `기기당 하루 20장까지 허용한다`() {
        repeat(20) { assertTrue(quota.tryAcquire("device-a")) }
        assertFalse(quota.tryAcquire("device-a"))
    }

    @Test
    fun `기기마다 따로 센다`() {
        repeat(20) { quota.tryAcquire("device-a") }
        assertTrue(quota.tryAcquire("device-b"))
    }

    @Test
    fun `날짜가 바뀌면 초기화된다`() {
        repeat(20) { quota.tryAcquire("device-a") }
        // 서울 기준 자정이 지나면 (UTC 15시) 다시 허용
        now = Instant.parse("2026-12-11T15:00:01Z")
        assertTrue(quota.tryAcquire("device-a"))
    }

    @Test
    fun `서울 자정 전이면 UTC 날짜가 바뀌어도 그대로 센다`() {
        now = Instant.parse("2026-12-11T14:00:00Z")
        repeat(20) { quota.tryAcquire("device-a") }
        now = Instant.parse("2026-12-11T14:59:59Z")
        assertFalse(quota.tryAcquire("device-a"))
    }

    @Test
    fun `생성에 실패해 되돌리면 한 장을 다시 쓸 수 있다`() {
        repeat(20) { quota.tryAcquire("device-a") }
        quota.release("device-a")
        assertTrue(quota.tryAcquire("device-a"))
    }

    @Test
    fun `날짜가 바뀌면 지난 날 기록을 지운다`() {
        quota.tryAcquire("device-a")
        quota.tryAcquire("device-b")
        now = Instant.parse("2026-12-11T15:00:01Z")
        quota.tryAcquire("device-c")
        assertEquals(1, quota.size())
    }

    @Test
    fun `서로 다른 기기여도 전체 41번째는 막는다`() {
        repeat(40) { assertTrue(quota.tryAcquire("device-$it")) }
        assertFalse(quota.tryAcquire("device-40"))
    }

    @Test
    fun `전체 한도도 날짜가 바뀌면 다시 허용한다`() {
        repeat(40) { quota.tryAcquire("device-$it") }
        now = Instant.parse("2026-12-11T15:00:01Z")
        assertTrue(quota.tryAcquire("device-40"))
    }

    @Test
    fun `되돌리면 전체 한도에서도 한 장이 돌아온다`() {
        repeat(40) { quota.tryAcquire("device-$it") }
        quota.release("device-0")
        assertTrue(quota.tryAcquire("device-40"))
    }
}
