package com.minju.widgetbloom.server.wallpaper

import com.google.genai.Client
import com.google.genai.types.GenerateContentConfig
import com.google.genai.types.HttpOptions
import com.google.genai.types.ImageConfig
import java.io.ByteArrayOutputStream
import javax.imageio.ImageIO
import org.springframework.context.annotation.Profile
import org.springframework.stereotype.Component

/**
 * real 프로필 전용. Gemini 유료 호출이라 민주가 직접 켠다. 테스트에서는 쓰지 않는다.
 * 키는 환경변수 GEMINI_API_KEY로만 읽는다.
 */
@Component
@Profile("real")
class GeminiImageGenerator : ImageGenerator {
    // 키가 없으면 서버가 뜰 때 바로 실패한다. 첫 요청까지 미루지 않는다.
    private val client: Client = createClient()

    private fun createClient(): Client {
        val key = System.getenv("GEMINI_API_KEY")
        check(!key.isNullOrBlank()) { "GEMINI_API_KEY 환경변수가 없음" }
        // 앱의 응답 제한(40초)보다 먼저 끝나야 앱이 502를 받을 수 있다
        val options = HttpOptions.builder().timeout(TIMEOUT_MILLIS).build()
        return Client.builder().apiKey(key).httpOptions(options).build()
    }

    override fun generate(prompt: String): ByteArray {
        val config = GenerateContentConfig.builder()
            .responseModalities("IMAGE")
            .imageConfig(ImageConfig.builder().aspectRatio("9:16").imageSize("1K"))
            .build()
        val response = client.models.generateContent(MODEL, prompt, config)
        val blob = response.parts().orEmpty().firstNotNullOfOrNull { it.inlineData().orElse(null) }
            ?: error("응답에 이미지가 없음")
        val bytes = blob.data().orElseThrow { IllegalStateException("이미지 데이터가 비어 있음") }
        return if (blob.mimeType().orElse("") == "image/png") bytes else toPng(bytes)
    }

    private fun toPng(bytes: ByteArray): ByteArray {
        val image = ImageIO.read(bytes.inputStream()) ?: error("이미지를 읽을 수 없음")
        return ByteArrayOutputStream().also { ImageIO.write(image, "png", it) }.toByteArray()
    }

    companion object {
        const val MODEL = "gemini-3.1-flash-image"
        const val TIMEOUT_MILLIS = 35_000
    }
}
