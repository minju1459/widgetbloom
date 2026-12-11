package com.minju.widgetbloom.server.wallpaper

import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.util.UUID
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import org.junit.jupiter.api.Test
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.web.server.LocalServerPort

/** 기본 프로필(fake)로 뜬다. Gemini를 부르지 않는다. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class WallpaperControllerTest {
    @LocalServerPort
    private var port: Int = 0

    private val client = HttpClient.newHttpClient()

    private fun post(json: String): HttpResponse<ByteArray> {
        val request = HttpRequest.newBuilder(URI("http://localhost:$port/api/v1/wallpapers"))
            .header("Content-Type", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString(json))
            .build()
        return client.send(request, HttpResponse.BodyHandlers.ofByteArray())
    }

    private fun body(prompt: String, deviceId: String = UUID.randomUUID().toString()) =
        """{"prompt":"$prompt","deviceId":"$deviceId"}"""

    @Test
    fun `fake 프로필은 PNG를 돌려준다`() {
        val response = post(body("비 오는 밤 네온 골목, 고양이 한 마리"))

        assertEquals(200, response.statusCode())
        assertEquals("image/png", response.headers().firstValue("Content-Type").get())
        val pngMagic = byteArrayOf(0x89.toByte(), 0x50, 0x4E, 0x47)
        assertContentEquals(pngMagic, response.body().copyOf(4))
    }

    @Test
    fun `60자는 되고 61자는 400`() {
        assertEquals(200, post(body("가".repeat(60))).statusCode())
        assertEquals(400, post(body("가".repeat(61))).statusCode())
    }

    @Test
    fun `빈 문장은 400`() {
        assertEquals(400, post(body("   ")).statusCode())
    }

    @Test
    fun `기기 ID가 없으면 400`() {
        assertEquals(400, post("""{"prompt":"고양이"}""").statusCode())
    }

    @Test
    fun `같은 기기의 21번째 요청은 429`() {
        val deviceId = UUID.randomUUID().toString()
        repeat(20) { assertEquals(200, post(body("고양이 $it", deviceId)).statusCode()) }

        assertEquals(429, post(body("고양이 21", deviceId)).statusCode())
    }
}
