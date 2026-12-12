package com.minju.widgetbloom.core.domain.util

import kotlin.coroutines.cancellation.CancellationException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SuspendRunCatchingTest {
    @Test
    fun `성공하면 값을 담는다`() {
        assertEquals(1, suspendRunCatching { 1 }.getOrNull())
    }

    @Test
    fun `예외는 실패로 담는다`() {
        val result = suspendRunCatching { error("실패") }
        assertTrue(result.exceptionOrNull() is IllegalStateException)
    }

    @Test(expected = CancellationException::class)
    fun `취소는 담지 않고 다시 던진다`() {
        suspendRunCatching { throw CancellationException("취소") }
    }
}
