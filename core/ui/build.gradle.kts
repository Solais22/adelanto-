plugins {
    id("amaranto.android.library")
    id("amaranto.android.compose")
}

android {
    namespace = "com.amaranto.core.ui"
}

// Piezas de interfaz que unen los datos con el sistema de diseño y comparten varias pantallas.
dependencies {
    api(project(":core:designsystem"))
    api(project(":data"))
}
