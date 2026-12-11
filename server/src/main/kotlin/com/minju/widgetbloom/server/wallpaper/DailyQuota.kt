package com.minju.widgetbloom.server.wallpaper

import java.time.Clock
import java.time.LocalDate
import java.util.concurrent.ConcurrentHashMap
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

/** 기기당 하루 생성 수 제한. 메모리에만 두므로 서버를 다시 켜면 초기화된다. 날짜는 [clock]의 시간대 기준. */
@Component
class DailyQuota(private val clock: Clock, private val limit: Int) {
    @Autowired
    constructor(clock: Clock) : this(clock, DEFAULT_LIMIT)

    private data class Usage(val date: LocalDate, val count: Int)

    private val usages = ConcurrentHashMap<String, Usage>()

    @Volatile
    private var sweptOn: LocalDate? = null

    /** 한 장을 쓸 수 있으면 세고 true. 한도를 넘으면 false. */
    fun tryAcquire(deviceId: String): Boolean {
        val today = LocalDate.now(clock)
        sweepOldDays(today)
        var acquired = false
        usages.compute(deviceId) { _, old ->
            val current = old?.takeIf { it.date == today } ?: Usage(today, 0)
            if (current.count < limit) {
                acquired = true
                current.copy(count = current.count + 1)
            } else {
                current
            }
        }
        return acquired
    }

    /** 생성에 실패한 한 장을 되돌린다. */
    fun release(deviceId: String) {
        val today = LocalDate.now(clock)
        usages.computeIfPresent(deviceId) { _, old ->
            if (old.date == today && old.count > 0) old.copy(count = old.count - 1) else old
        }
    }

    /** 날짜가 바뀌면 지난 날 기록을 지운다. 맵이 날마다 계속 커지지 않게 한다. */
    private fun sweepOldDays(today: LocalDate) {
        if (sweptOn == today) return
        sweptOn = today
        usages.entries.removeIf { it.value.date != today }
    }

    internal fun size(): Int = usages.size

    companion object {
        const val DEFAULT_LIMIT = 20
    }
}
