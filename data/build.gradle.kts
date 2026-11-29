plugins {
    id("amaranto.android.library")
    id("amaranto.android.hilt")
}

android {
    namespace = "com.amaranto.data"
}

dependencies {
    api(project(":core:model"))
    api(libs.kotlinx.coroutines.core)
    // api: el código que genera Hilt en la app necesita ver el tipo DataStore.
    api(libs.androidx.datastore.preferences)
}
