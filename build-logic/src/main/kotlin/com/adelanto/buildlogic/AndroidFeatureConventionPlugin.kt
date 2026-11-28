package com.adelanto.buildlogic

import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.project

/** Pantallas de la app: biblioteca de Android con Compose, Hilt y las dependencias comunes. */
class AndroidFeatureConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("adelanto.android.library")
            pluginManager.apply("adelanto.android.compose")
            pluginManager.apply("adelanto.android.hilt")

            dependencies {
                add("implementation", project(":core:designsystem"))
                add("implementation", project(":core:ui"))
                add("implementation", project(":data"))
                add("implementation", library("androidx-lifecycle-runtime-compose"))
                add("implementation", library("androidx-lifecycle-viewmodel-compose"))
                add("implementation", library("androidx-hilt-lifecycle-viewmodel-compose"))
            }
        }
    }
}
