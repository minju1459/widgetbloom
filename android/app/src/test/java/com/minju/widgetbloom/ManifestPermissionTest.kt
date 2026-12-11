package com.minju.widgetbloom

import java.io.File
import java.util.Properties
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** 기획서 001: 저장소 권한 없이 동작해야 한다. 라이브러리가 끼워 넣는 권한까지 보려고 병합된 Manifest를 읽는다. */
class ManifestPermissionTest {
    private val mergedManifest: String by lazy {
        val props = Properties()
        javaClass.classLoader!!.getResourceAsStream(
            "com/android/tools/test_config.properties"
        ).use {
            props.load(it)
        }
        File(props.getProperty("android_merged_manifest")).readText()
    }

    @Test
    fun `저장소·사진 읽기 권한이 없다`() {
        listOf(
            "android.permission.READ_EXTERNAL_STORAGE",
            "android.permission.WRITE_EXTERNAL_STORAGE",
            "android.permission.READ_MEDIA_IMAGES",
            "android.permission.READ_MEDIA_VISUAL_USER_SELECTED"
        ).forEach { permission ->
            assertFalse("$permission 이 Manifest에 있음", mergedManifest.contains("\"$permission\""))
        }
    }

    @Test
    fun `배경화면 설정 권한이 있다`() {
        assertTrue(mergedManifest.contains("\"android.permission.SET_WALLPAPER\""))
    }
}
