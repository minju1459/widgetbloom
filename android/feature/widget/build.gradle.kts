plugins {
    alias(libs.plugins.widgetbloom.android.library)
    alias(libs.plugins.widgetbloom.android.compose)
    alias(libs.plugins.widgetbloom.android.hilt)
}

android {
    namespace = "com.minju.widgetbloom.feature.widget"
}

dependencies {
    implementation(project(":core:domain"))
    implementation(libs.androidx.glance.appwidget)
    implementation(libs.androidx.glance.material3)
    testImplementation(libs.androidx.glance.appwidget.testing)
}
