package com.minju.widgetbloom.server

import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.junit.jupiter.api.Test
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.web.server.LocalServerPort

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class HealthControllerTest {
    @LocalServerPort
    private var port: Int = 0

    @Test
    fun `health는 ok를 돌려준다`() {
        val request = HttpRequest.newBuilder(URI("http://localhost:$port/health")).GET().build()

        val response = HttpClient.newHttpClient().send(
            request,
            HttpResponse.BodyHandlers.ofString()
        )

        assertEquals(200, response.statusCode())
        assertTrue(response.body().contains("\"status\":\"ok\""))
    }
}
