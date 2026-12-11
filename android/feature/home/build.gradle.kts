plugins {
    alias(libs.plugins.widgetbloom.android.feature)
}

android {
    namespace = "com.minju.widgetbloom.feature.home"
}

dependencies {
    implementation(libs.androidx.activity.compose)
    implementation(libs.coil.compose)
}
