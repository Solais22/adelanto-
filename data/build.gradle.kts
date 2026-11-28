plugins {
    id("adelanto.android.library")
    id("adelanto.android.hilt")
}

android {
    namespace = "com.adelanto.data"
}

dependencies {
    api(libs.kotlinx.coroutines.core)
    // api: el código que genera Hilt en la app necesita ver el tipo DataStore.
    api(libs.androidx.datastore.preferences)
}
