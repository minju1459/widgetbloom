package com.minju.widgetbloom.core.data.datasource.local

import org.junit.Assert.assertEquals
import org.junit.Test

class CenterCropTest {
    @Test
    fun `가로 사진은 양옆을 자른다`() {
        assertEquals(
            CropRect(x = 1156, y = 0, width = 1687, height = 3000),
            centerCrop9by16(4000, 3000)
        )
    }

    @Test
    fun `세로로 긴 사진은 위아래를 자른다`() {
        assertEquals(
            CropRect(x = 0, y = 611, width = 1000, height = 1777),
            centerCrop9by16(1000, 3000)
        )
    }

    @Test
    fun `정사각 사진은 양옆을 자른다`() {
        assertEquals(
            CropRect(x = 219, y = 0, width = 562, height = 1000),
            centerCrop9by16(1000, 1000)
        )
    }

    @Test
    fun `이미 9대16이면 그대로 둔다`() {
        assertEquals(
            CropRect(x = 0, y = 0, width = 1080, height = 1920),
            centerCrop9by16(1080, 1920)
        )
    }

    @Test
    fun `가로 사진은 자른 폭 기준으로 줄여 읽어 1080 아래로 떨어지지 않는다`() {
        // 4000x3000을 자르면 폭 1687. 2배로 줄이면 843이 되어 흐려지므로 1이어야 한다
        assertEquals(
            1,
            sampleSizeFor(cropWidth = centerCrop9by16(4000, 3000).width, targetWidth = 1080)
        )
    }

    @Test
    fun `큰 세로 사진은 1080 이상이 남는 만큼만 줄인다`() {
        assertEquals(
            4,
            sampleSizeFor(cropWidth = centerCrop9by16(4320, 7680).width, targetWidth = 1080)
        )
    }
}
