plugins {
    alias(libs.plugins.widgetbloom.android.application)
    alias(libs.plugins.widgetbloom.android.compose)
    alias(libs.plugins.widgetbloom.android.hilt)
}

android {
    namespace = "com.minju.widgetbloom"

    defaultConfig {
        applicationId = "com.minju.widgetbloom"
        versionCode = 1
        versionName = "0.1.0"
    }

    // ManifestPermissionTest가 병합된 Manifest 경로(test_config.properties)를 읽는다
    testOptions.unitTests.isIncludeAndroidResources = true
}

dependencies {
    implementation(project(":feature:home"))
    implementation(project(":feature:widget"))
    implementation(project(":core:data"))
    implementation(project(":core:designsystem"))
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.glance.appwidget)
    testImplementation(libs.junit)
}
