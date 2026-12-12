package com.minju.widgetbloom.core.domain.usecase

import com.minju.widgetbloom.core.domain.entity.Wallpaper
import com.minju.widgetbloom.core.domain.repository.WallpaperRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ApplyWallpaperUseCaseTest {
    private val repository = FakeWallpaperRepository()
    private val useCase = ApplyWallpaperUseCase(repository)

    @Test
    fun `사진은 읽기, 저장, 적용 순서로 진행한다`() = runTest {
        val result = useCase.fromPhoto("content://photo/1")

        assertTrue(result.isSuccess)
        assertEquals(listOf("read:content://photo/1", "save:null", "apply"), repository.calls)
    }

    @Test
    fun `바이트와 문장은 저장 후 적용한다`() = runTest {
        val result = useCase(byteArrayOf(1, 2), prompt = "비 오는 밤")

        assertEquals(
            Wallpaper(filePath = "/files/wallpaper/latest.png", prompt = "비 오는 밤"),
            result.getOrNull()
        )
        assertEquals(listOf("save:비 오는 밤", "apply"), repository.calls)
    }

    @Test
    fun `저장이 실패하면 적용하지 않는다`() = runTest {
        repository.failOnSave = true

        val result = useCase(byteArrayOf(1), prompt = null)

        assertTrue(result.isFailure)
        assertEquals(listOf("save:null"), repository.calls)
    }

    @Test
    fun `사진을 못 읽으면 저장도 적용도 하지 않는다`() = runTest {
        repository.failOnRead = true

        val result = useCase.fromPhoto("content://photo/1")

        assertTrue(result.isFailure)
        assertEquals(listOf("read:content://photo/1"), repository.calls)
    }
}

private class FakeWallpaperRepository : WallpaperRepository {
    val calls = mutableListOf<String>()
    var failOnRead = false
    var failOnSave = false
    private val latest = MutableStateFlow<Wallpaper?>(null)

    override suspend fun readPhoto(uri: String): Result<ByteArray> {
        calls += "read:$uri"
        if (failOnRead) return Result.failure(IllegalStateException("읽기 실패"))
        return Result.success(byteArrayOf(0))
    }

    override suspend fun save(bytes: ByteArray, prompt: String?): Result<Wallpaper> {
        calls += "save:$prompt"
        if (failOnSave) return Result.failure(IllegalStateException("저장 실패"))
        val saved = Wallpaper(filePath = "/files/wallpaper/latest.png", prompt = prompt)
        latest.value = saved
        return Result.success(saved)
    }

    override fun latest(): Flow<Wallpaper?> = latest

    override suspend fun apply(wallpaper: Wallpaper): Result<Wallpaper> {
        calls += "apply"
        return Result.success(wallpaper)
    }
}
