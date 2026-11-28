package com.adelanto.buildlogic

import com.android.build.api.dsl.LibraryExtension
import org.gradle.api.JavaVersion
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies

/** Bibliotecas de Android. */
class AndroidLibraryConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("com.android.library")

            extensions.configure<LibraryExtension> {
                compileSdk {
                    version = release(versionInt("compileSdk")) {
                        minorApiLevel = versionInt("compileSdkMinor")
                    }
                }
                defaultConfig {
                    minSdk = versionInt("minSdk")
                }
                compileOptions {
                    sourceCompatibility = JavaVersion.VERSION_17
                    targetCompatibility = JavaVersion.VERSION_17
                }
            }

            dependencies {
                add("testImplementation", library("junit"))
                add("testImplementation", library("kotlin-test-junit"))
            }
        }
    }
}
