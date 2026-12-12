package com.minju.widgetbloom.server.wallpaper

import java.time.Clock
import java.time.LocalDate
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component

/**
 * 하루 생성 수 제한. 기기당 [limit]장, 모든 기기 합쳐 [globalLimit]장.
 * 기기 ID를 계속 새로 만들어 보내도 전체 상한에서 막힌다.
 * 메모리에만 두므로 서버를 다시 켜면 초기화된다. 날짜는 [clock]의 시간대 기준.
 */
@Component
class DailyQuota(private val clock: Clock, private val limit: Int, private val globalLimit: Int) {
    @Autowired
    constructor(
        clock: Clock,
        @Value("\${widgetbloom.quota.global-daily-limit:$DEFAULT_GLOBAL_LIMIT}") globalLimit: Int
    ) : this(clock, DEFAULT_LIMIT, globalLimit)

    private val usages = HashMap<String, Int>()
    private var today: LocalDate? = null
    private var total = 0

    /** 한 장을 쓸 수 있으면 세고 true. 기기당 한도나 전체 한도를 넘으면 false. */
    @Synchronized
    fun tryAcquire(deviceId: String): Boolean {
        resetIfNewDay()
        val used = usages[deviceId] ?: 0
        if (used >= limit || total >= globalLimit) return false
        usages[deviceId] = used + 1
        total++
        return true
    }

    /** 생성에 실패한 한 장을 되돌린다. */
    @Synchronized
    fun release(deviceId: String) {
        resetIfNewDay()
        val used = usages[deviceId] ?: return
        if (used > 0) {
            usages[deviceId] = used - 1
            total--
        }
    }

    /** 날짜가 바뀌면 기기별 기록과 전체 수를 모두 지운다. 맵이 날마다 계속 커지지 않는다. */
    private fun resetIfNewDay() {
        val now = LocalDate.now(clock)
        if (today == now) return
        today = now
        usages.clear()
        total = 0
    }

    @Synchronized
    internal fun size(): Int = usages.size

    companion object {
        const val DEFAULT_LIMIT = 20
        const val DEFAULT_GLOBAL_LIMIT = 40
    }
}
