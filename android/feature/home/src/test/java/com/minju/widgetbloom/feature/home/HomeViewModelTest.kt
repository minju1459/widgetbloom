package com.minju.widgetbloom.feature.home

import com.minju.widgetbloom.core.domain.ApplyWallpaperUseCase
import com.minju.widgetbloom.core.domain.WallpaperRepository
import com.minju.widgetbloom.core.domain.model.Wallpaper
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.orbitmvi.orbit.test.test

class HomeViewModelTest {
    private val repository = FakeWallpaperRepository()
    private fun viewModel() = HomeViewModel(ApplyWallpaperUseCase(repository))

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `사진 고르기를 누르면 사진 선택기를 연다`() = runTest {
        viewModel().test(this) {
            expectInitialState()
            containerHost.onPickPhotoClick()
            expectSideEffect(HomeSideEffect.OpenPhotoPicker)
        }
    }

    @Test
    fun `사진을 고르면 미리보기에 보인다`() = runTest {
        viewModel().test(this) {
            expectInitialState()
            containerHost.onPhotoPicked("content://photo/1")
            expectState { copy(previewUri = "content://photo/1") }
        }
    }

    @Test
    fun `선택을 취소하면 상태가 그대로다`() = runTest {
        viewModel().test(this) {
            expectInitialState()
            containerHost.onPhotoPicked(null)
            expectNoItems()
        }
    }

    @Test
    fun `적용에 성공하면 완료 SideEffect를 보낸다`() = runTest {
        viewModel().test(this) {
            expectInitialState()
            containerHost.onPhotoPicked("content://photo/1")
            expectState { copy(previewUri = "content://photo/1") }
            containerHost.onApplyClick()
            expectState { copy(isApplying = true) }
            expectState { copy(isApplying = false) }
            expectSideEffect(HomeSideEffect.Applied)
        }
    }

    @Test
    fun `적용에 실패하면 에러를 보여준다`() = runTest {
        repository.failOnApply = true
        viewModel().test(this) {
            expectInitialState()
            containerHost.onPhotoPicked("content://photo/1")
            expectState { copy(previewUri = "content://photo/1") }
            containerHost.onApplyClick()
            expectState { copy(isApplying = true) }
            expectState { copy(isApplying = false, error = HomeError.ApplyFailed) }
        }
    }

    @Test
    fun `적용 중에 다시 눌러도 한 번만 적용한다`() = runTest {
        val gate = CompletableDeferred<Unit>()
        repository.applyGate = gate
        viewModel().test(this) {
            expectInitialState()
            containerHost.onPhotoPicked("content://photo/1")
            expectState { copy(previewUri = "content://photo/1") }
            containerHost.onApplyClick()
            expectState { copy(isApplying = true) }
            containerHost.onApplyClick()
            // 두 번째 탭이 첫 적용이 끝나기 전에 처리되게 한다
            this@runTest.testScheduler.runCurrent()
            gate.complete(Unit)
            expectState { copy(isApplying = false) }
            expectSideEffect(HomeSideEffect.Applied)
        }
        assertEquals(1, repository.applyCount)
    }

    @Test
    fun `미리보기가 없으면 적용하지 않는다`() = runTest {
        viewModel().test(this) {
            expectInitialState()
            containerHost.onApplyClick()
            expectNoItems()
        }
    }

    @Test
    fun `새 사진을 고르면 이전 에러를 지운다`() = runTest {
        repository.failOnApply = true
        viewModel().test(this) {
            expectInitialState()
            containerHost.onPhotoPicked("content://photo/1")
            expectState { copy(previewUri = "content://photo/1") }
            containerHost.onApplyClick()
            expectState { copy(isApplying = true) }
            expectState { copy(isApplying = false, error = HomeError.ApplyFailed) }
            containerHost.onPhotoPicked("content://photo/2")
            expectState { copy(previewUri = "content://photo/2", error = null) }
        }
    }
}

private class FakeWallpaperRepository : WallpaperRepository {
    var failOnApply = false
    var applyGate: CompletableDeferred<Unit>? = null
    var applyCount = 0

    override suspend fun readPhoto(uri: String): ByteArray = byteArrayOf(0)

    override suspend fun save(bytes: ByteArray, prompt: String?): Wallpaper =
        Wallpaper(filePath = "/latest.png", prompt = prompt)

    override fun latest(): Flow<Wallpaper?> = flowOf(null)

    override suspend fun apply(wallpaper: Wallpaper): Wallpaper {
        applyCount++
        applyGate?.await()
        if (failOnApply) error("적용 실패")
        return wallpaper
    }
}
