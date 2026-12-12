package plugins

import ext.library
import ext.libs
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies

/**
 * :feature:* 모듈 공통 설정.
 * feature는 core:domain과 core:ui만 바라보고, 다른 feature나 core:data를 직접 참조하지 않는다.
 *
 * plugin id : [widgetbloom.android.feature]
 */
class AndroidFeatureConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("widgetbloom.android.library")
            pluginManager.apply("widgetbloom.android.compose")
            pluginManager.apply("widgetbloom.android.hilt")

            dependencies {
                add("implementation", project(":core:domain"))
                add("implementation", project(":core:ui"))
                add("implementation", libs.library("orbit-viewmodel"))
                add("implementation", libs.library("orbit-compose"))
                add("implementation", libs.library("androidx-hilt-navigation-compose"))
                add("implementation", libs.library("androidx-lifecycle-runtime-compose"))
                add("testImplementation", libs.library("orbit-test"))
            }
        }
    }
}
