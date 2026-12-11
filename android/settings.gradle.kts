pluginManagement {
    includeBuild("build-logic")
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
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
