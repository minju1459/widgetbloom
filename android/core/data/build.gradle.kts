plugins {
    alias(libs.plugins.widgetbloom.android.library)
    alias(libs.plugins.widgetbloom.android.hilt)
}

android {
    namespace = "com.minju.widgetbloom.core.data"
}

dependencies {
    implementation(project(":core:domain"))
    implementation(project(":core:network"))
    implementation(libs.androidx.datastore.preferences)
    testImplementation(libs.okhttp.mockwebserver)
}
