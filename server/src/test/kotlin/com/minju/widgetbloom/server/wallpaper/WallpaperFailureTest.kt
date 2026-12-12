package com.minju.widgetbloom.server.wallpaper

import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.util.UUID
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.junit.jupiter.api.Test
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.context.TestConfiguration
import org.springframework.boot.test.web.server.LocalServerPort
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Import
import org.springframework.context.annotation.Primary

/** 생성기가 실패할 때 502와 JSON 본문이 나가는지. Gemini를 부르지 않는다. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Import(WallpaperFailureTest.FailingGenerator::class)
class WallpaperFailureTest {
    @TestConfiguration
    class FailingGenerator {
        @Bean
        @Primary
        fun failingImageGenerator() = ImageGenerator { error("모델 오류") }
    }

    @LocalServerPort
    private var port: Int = 0

    private fun post(json: String): HttpResponse<String> {
        val request = HttpRequest.newBuilder(URI("http://localhost:$port/api/v1/wallpapers"))
            .header("Content-Type", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString(json))
            .build()
        return HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString())
    }

    @Test
    fun `생성기가 실패하면 502와 에러 JSON`() {
        val response = post("""{"prompt":"고양이","deviceId":"${UUID.randomUUID()}"}""")

        assertEquals(502, response.statusCode())
        assertTrue(response.body().contains("\"code\":\"generation_failed\""))
    }

    @Test
    fun `깨진 JSON은 400이고 내부 문구를 내보내지 않는다`() {
        val response = post("""{"prompt":""")

        assertEquals(400, response.statusCode())
        assertTrue(response.body().contains("\"message\":\"잘못된 요청\""))
        assertTrue(!response.body().contains("Jackson") && !response.body().contains("JSON parse"))
    }
}
