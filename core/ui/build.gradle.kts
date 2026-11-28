plugins {
    id("adelanto.android.library")
    id("adelanto.android.compose")
}

android {
    namespace = "com.adelanto.core.ui"
}

// Piezas de interfaz que unen los datos con el sistema de diseño y comparten varias pantallas.
dependencies {
    api(project(":core:designsystem"))
    api(project(":data"))
}
