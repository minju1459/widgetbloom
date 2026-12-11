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
}

dependencies {
    implementation(project(":feature:generate"))
    implementation(project(":feature:widget"))
    implementation(project(":core:data"))
    implementation(project(":core:designsystem"))
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
}
