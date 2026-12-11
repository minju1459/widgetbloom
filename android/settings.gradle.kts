pluginManagement {
    includeBuild("build-logic")
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

plugins {
    // 필요한 JDK(toolchain)가 없으면 Gradle이 내려받는다. Android Studio 내장 JDK 버전과 상관없이 빌드되게 함
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "widgetbloom"

include(":app")
include(":feature:generate")
include(":feature:widget")
include(":core:domain")
include(":core:data")
include(":core:network")
include(":core:designsystem")
