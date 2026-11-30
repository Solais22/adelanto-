plugins {
    id("amaranto.android.library")
    id("amaranto.android.hilt")
}

android {
    namespace = "com.amaranto.data"
}

dependencies {
    api(project(":core:model"))
    implementation(project(":core:docx"))
    api(libs.kotlinx.coroutines.core)
    // api: el código que genera Hilt en la app necesita ver el tipo DataStore.
    api(libs.androidx.datastore.preferences)

    implementation(libs.androidx.room3.runtime)
    implementation(libs.androidx.sqlite.framework)
    // KSP lo aplica el plugin de Hilt; desde aquí se le nombra por texto.
    "ksp"(libs.androidx.room3.compiler)
}
