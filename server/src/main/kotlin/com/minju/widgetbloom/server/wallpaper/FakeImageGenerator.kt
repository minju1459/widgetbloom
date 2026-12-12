package com.minju.widgetbloom.server.wallpaper

import org.springframework.context.annotation.Profile
import org.springframework.core.io.ClassPathResource
import org.springframework.stereotype.Component

/** 외부 호출 없이 리소스 PNG를 돌려준다. 개발·테스트 기본값. */
@Component
@Profile("!real")
class FakeImageGenerator : ImageGenerator {
    private val image: ByteArray by lazy {
        ClassPathResource("fake/wallpaper.png").inputStream.use { it.readBytes() }
    }

    override fun generate(prompt: String): ByteArray = image
}
