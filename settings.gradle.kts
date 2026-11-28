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

rootProject.name = "ADELANTO"

include(":app")
include(":core:model", ":core:engine", ":core:designsystem", ":core:ui")
include(":data")
include(":feature:home", ":feature:library", ":feature:templates", ":feature:settings", ":feature:editor")
// core:layout y core:docx se crean cuando tengan contenido (maquetación y archivos Word).
