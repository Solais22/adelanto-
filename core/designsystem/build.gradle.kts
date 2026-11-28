plugins {
    id("adelanto.android.library")
    id("adelanto.android.compose")
}

android {
    namespace = "com.adelanto.core.designsystem"
}

dependencies {
    // Estas tres forman parte de la interfaz pública de los componentes.
    api(platform(libs.androidx.compose.bom))
    api(libs.androidx.compose.ui)
    api(libs.androidx.compose.foundation)
    api(libs.androidx.compose.material3)
    api(libs.androidx.compose.animation)

    implementation(libs.androidx.activity.compose)
    implementation(libs.haze)
    implementation(libs.haze.blur)
}
