plugins {
    id("amaranto.android.application")
    id("amaranto.android.compose")
    id("amaranto.android.hilt")
}

android {
    namespace = "com.amaranto.app"

    defaultConfig {
        applicationId = "com.amaranto.app"
        versionCode = 1
        versionName = "0.2.0"
    }

    buildFeatures {
        // La versión se muestra en "Acerca de".
        buildConfig = true
    }

    buildTypes {
        release {
            // La optimización y la firma se configuran en la fase de lanzamiento (Parte 5).
            isMinifyEnabled = false
        }
    }
}

dependencies {
    implementation(project(":core:designsystem"))
    implementation(project(":core:ui"))
    implementation(project(":data"))
    implementation(project(":feature:home"))
    implementation(project(":feature:library"))
    implementation(project(":feature:templates"))
    implementation(project(":feature:settings"))
    implementation(project(":feature:editor"))

    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.hilt.lifecycle.viewmodel.compose)
}
