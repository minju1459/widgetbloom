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
        val tooLong = text.length > MAX_PROMPT_LENGTH
        if (tooLong) throw InvalidRequestException("문장은 ${MAX_PROMPT_LENGTH}자까지")
        // 앱은 설치할 때 만든 UUID를 보낸다. 다른 형식은 받지 않는다.
        if (!UUID_PATTERN.matches(device)) throw InvalidRequestException("기기 ID 형식이 아님")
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
        private val UUID_PATTERN =
            Regex("^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$")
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

    @ExceptionHandler(InvalidRequestException::class)
    fun badRequest(e: InvalidRequestException) =
        error(HttpStatus.BAD_REQUEST, "invalid_request", e.message ?: BAD_REQUEST_MESSAGE)

    // 파싱 오류 문구에는 내부 클래스 이름이 들어 있어서 고정 문구만 돌려준다
    @ExceptionHandler(HttpMessageNotReadableException::class)
    fun unreadable(e: HttpMessageNotReadableException) =
        error(HttpStatus.BAD_REQUEST, "invalid_request", BAD_REQUEST_MESSAGE)

    @ExceptionHandler(DailyLimitExceededException::class)
    fun tooMany(e: DailyLimitExceededException) =
        error(HttpStatus.TOO_MANY_REQUESTS, "daily_limit", "오늘 만들 수 있는 수를 다 썼음")

    @ExceptionHandler(GenerationFailedException::class)
    fun badGateway(e: GenerationFailedException) =
        error(HttpStatus.BAD_GATEWAY, "generation_failed", "이미지 생성 실패")

    private fun error(
        status: HttpStatus,
        code: String,
        message: String
    ): ResponseEntity<ErrorResponse> {
        val body = ErrorResponse(code, message)
        return ResponseEntity.status(status).contentType(MediaType.APPLICATION_JSON).body(body)
    }

    private companion object {
        const val BAD_REQUEST_MESSAGE = "잘못된 요청"
    }
}
