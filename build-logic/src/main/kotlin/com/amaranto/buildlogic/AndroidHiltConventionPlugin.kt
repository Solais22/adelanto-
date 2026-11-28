package com.amaranto.buildlogic

import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies

/** Inyección de dependencias con Hilt y KSP. Se aplica después del complemento de Android. */
class AndroidHiltConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("com.google.devtools.ksp")
            pluginManager.apply("com.google.dagger.hilt.android")

            dependencies {
                add("implementation", library("hilt-android"))
                add("ksp", library("hilt-compiler"))
                // Permite al compilador de Hilt leer los metadatos de esta versión de Kotlin.
                add("ksp", library("kotlin-metadata-jvm"))
            }
        }
    }
}
