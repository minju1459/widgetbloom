package com.minju.widgetbloom.server.wallpaper

import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.util.UUID
import kotlin.test.assertEquals
import org.junit.jupiter.api.Test
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.web.server.LocalServerPort

/** 설정값으로 전체 하루 상한이 들어가는지. 빨리 돌도록 상한을 3으로 낮춘다. fake 프로필. */
@SpringBootTest(
    webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
    properties = ["widgetbloom.quota.global-daily-limit=3"]
)
class WallpaperGlobalLimitTest {
    @LocalServerPort
    private var port: Int = 0

    private fun post(deviceId: String): Int {
        val request = HttpRequest.newBuilder(URI("http://localhost:$port/api/v1/wallpapers"))
            .header("Content-Type", "application/json")
            .POST(
                HttpRequest.BodyPublishers.ofString("""{"prompt":"고양이","deviceId":"$deviceId"}""")
            )
            .build()
        return HttpClient.newHttpClient().send(
            request,
            HttpResponse.BodyHandlers.discarding()
        ).statusCode()
    }

    @Test
    fun `서로 다른 기기로 전체 상한을 넘으면 429`() {
        repeat(3) { assertEquals(200, post(UUID.randomUUID().toString())) }

        assertEquals(429, post(UUID.randomUUID().toString()))
    }
}
