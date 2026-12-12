package com.minju.widgetbloom.server

import java.time.Clock
import java.time.ZoneId
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.context.annotation.Bean

@SpringBootApplication
class WidgetbloomServerApplication {
    /** 하루 한도의 날짜 기준. 사용자가 한국에 있으니 서울 시간. */
    @Bean
    fun clock(): Clock = Clock.system(ZoneId.of("Asia/Seoul"))
}

fun main(args: Array<String>) {
    runApplication<WidgetbloomServerApplication>(*args)
}
