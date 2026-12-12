plugins {
    `kotlin-dsl`
}

group = "com.minju.widgetbloom.buildlogic"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

dependencies {
    compileOnly(libs.android.gradle.plugin)
    compileOnly(libs.kotlin.gradle.plugin)
    compileOnly(libs.compose.gradle.plugin)
    compileOnly(libs.ksp.gradle.plugin)
}

gradlePlugin {
    plugins {
        register("androidApplication") {
            id = "widgetbloom.android.application"
            implementationClass = "plugins.AndroidApplicationConventionPlugin"
        }
        register("androidLibrary") {
            id = "widgetbloom.android.library"
            implementationClass = "plugins.AndroidLibraryConventionPlugin"
        }
        register("androidCompose") {
            id = "widgetbloom.android.compose"
            implementationClass = "plugins.AndroidComposeConventionPlugin"
        }
        register("androidHilt") {
            id = "widgetbloom.android.hilt"
            implementationClass = "plugins.AndroidHiltConventionPlugin"
        }
        register("androidFeature") {
            id = "widgetbloom.android.feature"
            implementationClass = "plugins.AndroidFeatureConventionPlugin"
        }
        register("jvmLibrary") {
            id = "widgetbloom.jvm.library"
            implementationClass = "plugins.JvmLibraryConventionPlugin"
        }
    }
}
