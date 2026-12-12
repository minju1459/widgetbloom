package com.minju.widgetbloom.core.data.repository

import com.minju.widgetbloom.core.data.datasource.WallpaperLocalDataSource
import com.minju.widgetbloom.core.domain.entity.Wallpaper
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WallpaperRepositoryImplTest {
    private val wallpaper = Wallpaper(filePath = "/latest.png", prompt = null)

    @Test
    fun `DataSource가 성공하면 값을 Result에 담는다`() = runTest {
        val repository = WallpaperRepositoryImpl(FakeLocalDataSource(fail = false))

        assertEquals(wallpaper, repository.apply(wallpaper).getOrNull())
    }

    @Test
    fun `DataSource가 던진 예외는 밖으로 나가지 않고 실패로 담긴다`() = runTest {
        val repository = WallpaperRepositoryImpl(FakeLocalDataSource(fail = true))

        assertTrue(repository.readPhoto("content://x").exceptionOrNull() is IOException)
        assertTrue(repository.save(byteArrayOf(0), null).exceptionOrNull() is IOException)
        assertTrue(repository.apply(wallpaper).exceptionOrNull() is IOException)
    }

    private inner class FakeLocalDataSource(private val fail: Boolean) : WallpaperLocalDataSource {
        private fun <T> orFail(value: T): T = if (fail) throw IOException("실패") else value

        override suspend fun readPhoto(uri: String): ByteArray = orFail(byteArrayOf(0))

        override suspend fun savePending(bytes: ByteArray, prompt: String?): Wallpaper =
            orFail(wallpaper)

        override fun latest(): Flow<Wallpaper?> = flowOf(null)

        override suspend fun setWallpaper(wallpaper: Wallpaper): Wallpaper = orFail(wallpaper)
    }
}
