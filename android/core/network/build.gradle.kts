plugins {
    alias(libs.plugins.widgetbloom.android.library)
    alias(libs.plugins.widgetbloom.android.hilt)
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "com.minju.widgetbloom.core.network"
}

dependencies {
    implementation(libs.retrofit)
    implementation(libs.retrofit.kotlinx.serialization)
    implementation(libs.okhttp)
    implementation(libs.kotlinx.serialization.json)
    testImplementation(libs.okhttp.mockwebserver)
}
