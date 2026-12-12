package com.minju.widgetbloom.core.data.repository

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.minju.widgetbloom.core.data.datasource.local.DeviceDataSourceImpl
import com.minju.widgetbloom.core.data.datasource.remote.WallpaperGeneratorDataSourceImpl
import com.minju.widgetbloom.core.domain.entity.ImageGenerationError
import com.minju.widgetbloom.core.domain.entity.ImageGenerationException
import com.minju.widgetbloom.core.network.di.RetrofitModule
import com.minju.widgetbloom.core.network.di.ServiceModule
import java.io.File
import java.nio.file.Files
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.test.runTest
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okio.Buffer
import org.junit.After
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class ImageGeneratorRepositoryImplTest {
    private val server = MockWebServer()
    private val dir: File = Files.createTempDirectory("datastore").toFile()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private lateinit var repository: ImageGeneratorRepositoryImpl

    @Before
    fun setUp() {
        server.start()
        // 실제 앱은 40초. 시간 초과 테스트가 오래 걸리지 않게 1초로 줄인다
        val client = OkHttpClient.Builder().readTimeout(1, TimeUnit.SECONDS).build()
        val dataStore = PreferenceDataStoreFactory.create(scope = scope) {
            File(dir, "test.preferences_pb")
        }
        repository =
            ImageGeneratorRepositoryImpl(
                WallpaperGeneratorDataSourceImpl(
                    ServiceModule.provideWallpaperService(
                        RetrofitModule.createRetrofit(server.url("/").toString(), client)
                    )
                ),
                DeviceDataSourceImpl(dataStore)
            )
    }

    @After
    fun tearDown() {
        server.shutdown()
        scope.cancel()
        dir.deleteRecursively()
    }

    @Test
    fun `200이면 PNG 바이트를 돌려주고 문장과 기기 ID를 보낸다`() = runTest {
        server.enqueue(
            MockResponse().setResponseCode(200).setBody(Buffer().write(PNG))
        )

        val bytes = repository.generate("비 오는 밤").getOrThrow()

        assertArrayEquals(PNG, bytes)
        val request = server.takeRequest()
        assertEquals("/api/v1/wallpapers", request.path)
        val body = request.body.readUtf8()
        assertTrue(body, body.contains("\"prompt\":\"비 오는 밤\""))
        assertTrue(body, Regex("\"deviceId\":\"[0-9a-f-]{36}\"").containsMatchIn(body))
    }

    @Test
    fun `기기 ID는 한 번 만들면 계속 같은 값을 쓴다`() = runTest {
        repeat(2) {
            server.enqueue(
                MockResponse().setResponseCode(200).setBody(Buffer().write(PNG))
            )
        }

        repository.generate("하나")
        repository.generate("둘")

        val id = Regex("\"deviceId\":\"([^\"]+)\"")
        val first = id.find(server.takeRequest().body.readUtf8())!!.groupValues[1]
        val second = id.find(server.takeRequest().body.readUtf8())!!.groupValues[1]
        assertEquals(first, second)
    }

    @Test
    fun `200이어도 PNG가 아니면 Server`() = runTest {
        server.enqueue(MockResponse().setResponseCode(200).setBody("<html>oops</html>"))

        val error = repository.generate("고양이").exceptionOrNull()

        assertEquals(ImageGenerationError.Server, (error as ImageGenerationException).error)
    }

    @Test
    fun `400은 InvalidPrompt`() = runTest { assertError(400, ImageGenerationError.InvalidPrompt) }

    @Test
    fun `429는 DailyLimit`() = runTest { assertError(429, ImageGenerationError.DailyLimit) }

    @Test
    fun `502는 Server`() = runTest { assertError(502, ImageGenerationError.Server) }

    @Test
    fun `응답이 늦으면 Timeout`() = runTest {
        server.enqueue(MockResponse().setResponseCode(200).setHeadersDelay(3, TimeUnit.SECONDS))
        assertGenerationError(ImageGenerationError.Timeout)
    }

    @Test
    fun `서버에 연결하지 못하면 Network`() = runTest {
        server.shutdown()
        assertGenerationError(ImageGenerationError.Network)
    }

    private suspend fun assertError(code: Int, expected: ImageGenerationError) {
        server.enqueue(MockResponse().setResponseCode(code).setBody("{\"code\":\"x\"}"))
        assertGenerationError(expected)
    }

    private suspend fun assertGenerationError(expected: ImageGenerationError) {
        val error = repository.generate("고양이").exceptionOrNull()
        assertEquals(expected, (error as ImageGenerationException).error)
    }
}

private val PNG = byteArrayOf(0x89.toByte(), 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A, 1, 2, 3)
