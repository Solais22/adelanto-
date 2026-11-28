package com.adelanto.buildlogic

import org.gradle.api.Project
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.kotlin.dsl.getByType

/** Acceso al catálogo de versiones desde los complementos. */
internal fun Project.library(alias: String) =
    extensions.getByType<VersionCatalogsExtension>().named("libs").findLibrary(alias).get()

internal fun Project.versionInt(alias: String): Int =
    extensions.getByType<VersionCatalogsExtension>().named("libs").findVersion(alias).get().requiredVersion.toInt()
