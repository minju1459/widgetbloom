plugins {
    alias(libs.plugins.widgetbloom.android.library)
    alias(libs.plugins.widgetbloom.android.hilt)
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "com.minju.widgetbloom.core.network"
}

dependencies {
    // core:data가 WallpaperApi의 Response·OkHttpClient 타입을 쓰므로 api로 연다
    api(libs.retrofit)
    implementation(libs.retrofit.kotlinx.serialization)
    api(libs.okhttp)
    implementation(libs.kotlinx.serialization.json)
    testImplementation(libs.okhttp.mockwebserver)
}
