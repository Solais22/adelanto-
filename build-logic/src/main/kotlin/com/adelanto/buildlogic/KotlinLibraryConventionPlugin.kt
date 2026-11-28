package com.adelanto.buildlogic

import org.gradle.api.JavaVersion
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.plugins.JavaPluginExtension
import org.gradle.api.tasks.testing.Test
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.named
import org.gradle.testing.jacoco.tasks.JacocoCoverageVerification
import org.gradle.testing.jacoco.tasks.JacocoReport
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinJvmProjectExtension

/** Módulos de Kotlin puro: Java 17, pruebas JUnit y cobertura mínima del 80 %. */
class KotlinLibraryConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("java-library")
            pluginManager.apply("jacoco")
            pluginManager.apply("org.jetbrains.kotlin.jvm")

            extensions.configure<JavaPluginExtension> {
                sourceCompatibility = JavaVersion.VERSION_17
                targetCompatibility = JavaVersion.VERSION_17
            }
            extensions.configure<KotlinJvmProjectExtension> {
                compilerOptions.jvmTarget.set(JvmTarget.JVM_17)
            }

            dependencies {
                add("testImplementation", library("kotlin-test-junit"))
            }

            tasks.named<Test>("test") { finalizedBy("jacocoTestReport") }
            tasks.named<JacocoReport>("jacocoTestReport") { dependsOn("test") }
            tasks.named<JacocoCoverageVerification>("jacocoTestCoverageVerification") {
                dependsOn("test")
                violationRules {
                    rule {
                        limit {
                            counter = "LINE"
                            minimum = "0.80".toBigDecimal()
                        }
                    }
                }
            }
            tasks.named("check") { dependsOn("jacocoTestCoverageVerification") }
        }
    }
}
