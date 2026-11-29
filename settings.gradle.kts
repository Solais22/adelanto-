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

rootProject.name = "Amaranto"

include(":app")
include(":core:model", ":core:engine", ":core:layout", ":core:designsystem", ":core:ui")
include(":data")
include(":feature:home", ":feature:library", ":feature:templates", ":feature:settings", ":feature:editor")
// core:docx se crea cuando tenga contenido (archivos Word, etapa 2.4).
