package com.minju.widgetbloom.feature.home.model

/** 미리보기에 띄운 이미지. 사진은 Uri, AI 생성은 서버가 준 PNG 바이트와 입력한 문장. */
sealed interface PreviewImage {
    data class Photo(val uri: String) : PreviewImage

    class Generated(val bytes: ByteArray, val prompt: String) : PreviewImage {
        override fun equals(other: Any?): Boolean =
            other is Generated && prompt == other.prompt && bytes.contentEquals(other.bytes)

        override fun hashCode(): Int = 31 * prompt.hashCode() + bytes.contentHashCode()

        override fun toString(): String = "Generated(${bytes.size} bytes, prompt=$prompt)"
    }
}
