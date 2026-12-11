plugins {
    // 필요한 JDK(toolchain)가 없으면 Gradle이 내려받는다. Android Studio 내장 JDK 버전과 상관없이 빌드되게 함
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
    versionCatalogs {
        create("libs") {
            from(files("../gradle/libs.versions.toml"))
        }
    }
}

rootProject.name = "build-logic"
include(":convention")
