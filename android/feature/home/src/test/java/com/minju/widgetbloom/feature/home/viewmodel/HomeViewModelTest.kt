package com.minju.widgetbloom.feature.home.viewmodel

import com.minju.widgetbloom.core.domain.entity.ImageGenerationError
import com.minju.widgetbloom.core.domain.entity.ImageGenerationException
import com.minju.widgetbloom.core.domain.entity.Wallpaper
import com.minju.widgetbloom.core.domain.repository.ImageGeneratorRepository
import com.minju.widgetbloom.core.domain.repository.WallpaperRepository
import com.minju.widgetbloom.core.domain.usecase.ApplyWallpaperUseCase
import com.minju.widgetbloom.core.domain.usecase.GenerateImageUseCase
import com.minju.widgetbloom.feature.home.contract.HomeSideEffect
import com.minju.widgetbloom.feature.home.contract.HomeState
import com.minju.widgetbloom.feature.home.model.HomeError
import com.minju.widgetbloom.feature.home.model.PreviewImage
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
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.orbitmvi.orbit.test.test

class HomeViewModelTest {
    private val repository = FakeWallpaperRepository()
    private val generator = FakeImageGeneratorRepository()
    private fun viewModel() =
        HomeViewModel(ApplyWallpaperUseCase(repository), GenerateImageUseCase(generator))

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
            expectState { copy(preview = PreviewImage.Photo("content://photo/1")) }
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
            expectState { copy(preview = PreviewImage.Photo("content://photo/1")) }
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
            expectState { copy(preview = PreviewImage.Photo("content://photo/1")) }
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
            expectState { copy(preview = PreviewImage.Photo("content://photo/1")) }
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
            expectState { copy(preview = PreviewImage.Photo("content://photo/1")) }
            containerHost.onApplyClick()
            expectState { copy(isApplying = true) }
            expectState { copy(isApplying = false, error = HomeError.ApplyFailed) }
            containerHost.onPhotoPicked("content://photo/2")
            expectState { copy(preview = PreviewImage.Photo("content://photo/2"), error = null) }
        }
    }

    // 001 B: AI로 만들기

    @Test
    fun `AI로 만들기를 누르면 입력칸이 열린다`() = runTest {
        viewModel().test(this) {
            expectInitialState()
            containerHost.onAiClick()
            expectState { copy(isPromptOpen = true) }
        }
    }

    @Test
    fun `빈 입력과 공백만 있으면 만들기가 눌리지 않는다`() {
        assertFalse(HomeState(isPromptOpen = true, prompt = "").canGenerate)
        assertFalse(HomeState(isPromptOpen = true, prompt = "   ").canGenerate)
    }

    @Test
    fun `60자는 되고 61자는 만들기가 눌리지 않는다`() {
        assertTrue(HomeState(isPromptOpen = true, prompt = "가".repeat(60)).canGenerate)
        assertFalse(HomeState(isPromptOpen = true, prompt = "가".repeat(61)).canGenerate)
    }

    @Test
    fun `만드는 중에는 만들기가 눌리지 않는다`() {
        assertFalse(HomeState(isPromptOpen = true, prompt = "고양이", isGenerating = true).canGenerate)
    }

    @Test
    fun `하루 한도를 넘으면 만들기가 눌리지 않는다`() {
        val state =
            HomeState(
                isPromptOpen = true,
                prompt = "고양이",
                generateError = ImageGenerationError.DailyLimit
            )
        assertFalse(state.canGenerate)
        assertFalse(state.isRetryable)
    }

    @Test
    fun `다시 눌러서 나아질 수 있는 에러만 다시 시도로 보인다`() {
        val retryable =
            listOf(
                ImageGenerationError.Timeout,
                ImageGenerationError.Server,
                ImageGenerationError.Network
            )
        ImageGenerationError.entries.forEach { error ->
            assertEquals(
                error.name,
                error in retryable,
                HomeState(generateError = error).isRetryable
            )
        }
    }

    @Test
    fun `만들기에 성공하면 미리보기에 생성 이미지와 문장이 들어간다`() = runTest {
        generator.result = Result.success(byteArrayOf(7, 7))
        viewModel().test(this) {
            expectInitialState()
            containerHost.onPromptChange(" 비 오는 밤 ")
            expectState { copy(prompt = " 비 오는 밤 ") }
            containerHost.onGenerateClick()
            expectState { copy(isGenerating = true) }
            expectState {
                copy(
                    isGenerating = false,
                    preview = PreviewImage.Generated(byteArrayOf(7, 7), prompt = "비 오는 밤")
                )
            }
        }
        assertEquals(listOf("비 오는 밤"), generator.prompts)
    }

    @Test
    fun `에러 종류가 상태에 그대로 들어간다`() = runTest {
        ImageGenerationError.entries.forEach { error ->
            generator.result = Result.failure(ImageGenerationException(error))
            viewModel().test(this) {
                expectInitialState()
                containerHost.onPromptChange("고양이")
                expectState { copy(prompt = "고양이") }
                containerHost.onGenerateClick()
                expectState { copy(isGenerating = true) }
                expectState { copy(isGenerating = false, generateError = error) }
            }
        }
    }

    @Test
    fun `다시 시도하면 에러를 지우고 다시 만든다`() = runTest {
        generator.result = Result.failure(ImageGenerationException(ImageGenerationError.Timeout))
        viewModel().test(this) {
            expectInitialState()
            containerHost.onPromptChange("고양이")
            expectState { copy(prompt = "고양이") }
            containerHost.onGenerateClick()
            expectState { copy(isGenerating = true) }
            expectState { copy(isGenerating = false, generateError = ImageGenerationError.Timeout) }
            generator.result = Result.success(byteArrayOf(1))
            containerHost.onGenerateClick()
            expectState { copy(isGenerating = true, generateError = null) }
            expectState {
                copy(
                    isGenerating = false,
                    preview = PreviewImage.Generated(byteArrayOf(1), prompt = "고양이")
                )
            }
        }
    }

    @Test
    fun `생성 이미지를 적용하면 문장과 함께 저장한다`() = runTest {
        generator.result = Result.success(byteArrayOf(3))
        viewModel().test(this) {
            expectInitialState()
            containerHost.onPromptChange("고양이")
            expectState { copy(prompt = "고양이") }
            containerHost.onGenerateClick()
            expectState { copy(isGenerating = true) }
            expectState {
                copy(
                    isGenerating = false,
                    preview = PreviewImage.Generated(byteArrayOf(3), prompt = "고양이")
                )
            }
            containerHost.onApplyClick()
            expectState { copy(isApplying = true) }
            expectState { copy(isApplying = false) }
            expectSideEffect(HomeSideEffect.Applied)
        }
        assertEquals(listOf("고양이"), repository.savedPrompts)
    }

    @Test
    fun `사진을 고르면 이전 생성 에러를 지운다`() = runTest {
        generator.result = Result.failure(ImageGenerationException(ImageGenerationError.Server))
        viewModel().test(this) {
            expectInitialState()
            containerHost.onPromptChange("고양이")
            expectState { copy(prompt = "고양이") }
            containerHost.onGenerateClick()
            expectState { copy(isGenerating = true) }
            expectState { copy(isGenerating = false, generateError = ImageGenerationError.Server) }
            containerHost.onPhotoPicked("content://photo/1")
            expectState {
                copy(preview = PreviewImage.Photo("content://photo/1"), generateError = null)
            }
        }
    }

    @Test
    fun `하루 한도에 막힌 뒤 문장을 고치면 다시 만들 수 있다`() = runTest {
        generator.result = Result.failure(ImageGenerationException(ImageGenerationError.DailyLimit))
        viewModel().test(this) {
            expectInitialState()
            containerHost.onPromptChange("고양이")
            expectState { copy(prompt = "고양이") }
            containerHost.onGenerateClick()
            expectState { copy(isGenerating = true) }
            expectState {
                copy(isGenerating = false, generateError = ImageGenerationError.DailyLimit)
            }
            containerHost.onPromptChange("검은 고양이")
            expectState { copy(prompt = "검은 고양이", generateError = null) }
            assertTrue(containerHost.container.stateFlow.value.canGenerate)
        }
    }
}

private class FakeWallpaperRepository : WallpaperRepository {
    var failOnApply = false
    var applyGate: CompletableDeferred<Unit>? = null
    var applyCount = 0
    val savedPrompts = mutableListOf<String?>()

    override suspend fun readPhoto(uri: String): Result<ByteArray> = Result.success(byteArrayOf(0))

    override suspend fun save(bytes: ByteArray, prompt: String?): Result<Wallpaper> {
        savedPrompts += prompt
        return Result.success(Wallpaper(filePath = "/latest.png", prompt = prompt))
    }

    override fun latest(): Flow<Wallpaper?> = flowOf(null)

    override suspend fun apply(wallpaper: Wallpaper): Result<Wallpaper> {
        applyCount++
        applyGate?.await()
        if (failOnApply) return Result.failure(IllegalStateException("적용 실패"))
        return Result.success(wallpaper)
    }
}

private class FakeImageGeneratorRepository : ImageGeneratorRepository {
    var result: Result<ByteArray> = Result.success(byteArrayOf(0))
    val prompts = mutableListOf<String>()

    override suspend fun generate(prompt: String): Result<ByteArray> {
        prompts += prompt
        return result
    }
}
