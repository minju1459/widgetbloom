package com.minju.widgetbloom.server.wallpaper

import org.slf4j.LoggerFactory
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.http.converter.HttpMessageNotReadableException
import org.springframework.stereotype.Service
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

data class GenerateWallpaperRequest(val prompt: String? = null, val deviceId: String? = null)

data class ErrorResponse(val code: String, val message: String)

class InvalidRequestException(message: String) : RuntimeException(message)

class DailyLimitExceededException : RuntimeException("하루 한도 초과")

class GenerationFailedException(cause: Throwable) : RuntimeException("이미지 생성 실패", cause)

@Service
class WallpaperService(private val generator: ImageGenerator, private val quota: DailyQuota) {
    private val log = LoggerFactory.getLogger(javaClass)

    /** 검증 → 한도 → 생성. 생성이 실패하면 한도에서 되돌린다. */
    fun generate(prompt: String?, deviceId: String?): ByteArray {
        val text = prompt?.trim().orEmpty()
        val device = deviceId?.trim().orEmpty()
        if (text.isEmpty()) throw InvalidRequestException("문장이 비어 있음")
        if (text.length >
            MAX_PROMPT_LENGTH
        ) {
            throw InvalidRequestException("문장은 ${MAX_PROMPT_LENGTH}자까지")
        }
        if (device.isEmpty() ||
            device.length > MAX_DEVICE_ID_LENGTH
        ) {
            throw InvalidRequestException("기기 ID가 없음")
        }
        if (!quota.tryAcquire(device)) throw DailyLimitExceededException()
        return try {
            generator.generate(text)
        } catch (e: Exception) {
            quota.release(device)
            log.warn("이미지 생성 실패", e)
            throw GenerationFailedException(e)
        }
    }

    companion object {
        const val MAX_PROMPT_LENGTH = 60
        const val MAX_DEVICE_ID_LENGTH = 64
    }
}

@RestController
@RequestMapping("/api/v1/wallpapers")
class WallpaperController(private val service: WallpaperService) {
    @PostMapping
    fun generate(@RequestBody request: GenerateWallpaperRequest): ResponseEntity<ByteArray> =
        ResponseEntity.ok()
            .contentType(MediaType.IMAGE_PNG)
            .body(service.generate(request.prompt, request.deviceId))

    @ExceptionHandler(InvalidRequestException::class, HttpMessageNotReadableException::class)
    fun badRequest(e: Exception) = error(
        HttpStatus.BAD_REQUEST,
        "invalid_request",
        e.message ?: "잘못된 요청"
    )

    @ExceptionHandler(DailyLimitExceededException::class)
    fun tooMany(e: DailyLimitExceededException) =
        error(HttpStatus.TOO_MANY_REQUESTS, "daily_limit", "오늘 만들 수 있는 수를 다 썼음")

    @ExceptionHandler(GenerationFailedException::class)
    fun badGateway(e: GenerationFailedException) =
        error(HttpStatus.BAD_GATEWAY, "generation_failed", "이미지 생성 실패")

    private fun error(status: HttpStatus, code: String, message: String) = ResponseEntity.status(
        status
    ).contentType(MediaType.APPLICATION_JSON).body(ErrorResponse(code, message))
}
