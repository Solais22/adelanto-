package com.adelanto.buildlogic

import com.android.build.api.dsl.ApplicationExtension
import com.android.build.api.dsl.LibraryExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies

/** Activa Compose en un módulo que ya es aplicación o biblioteca de Android. */
class AndroidComposeConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("org.jetbrains.kotlin.plugin.compose")

            pluginManager.withPlugin("com.android.application") {
                extensions.configure<ApplicationExtension> { buildFeatures { compose = true } }
            }
            pluginManager.withPlugin("com.android.library") {
                extensions.configure<LibraryExtension> { buildFeatures { compose = true } }
            }

            dependencies {
                val bom = platform(library("androidx-compose-bom"))
                add("implementation", bom)
                add("implementation", library("androidx-compose-ui"))
                add("implementation", library("androidx-compose-foundation"))
                add("implementation", library("androidx-compose-animation"))
                add("implementation", library("androidx-compose-material3"))
                add("implementation", library("androidx-compose-ui-tooling-preview"))
                add("debugImplementation", library("androidx-compose-ui-tooling"))
            }
        }
    }
}
