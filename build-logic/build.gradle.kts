import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    `kotlin-dsl`
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

// compileOnly: las versiones reales las aporta el bloque plugins del proyecto raíz.
dependencies {
    compileOnly(libs.android.gradle.api)
    compileOnly(libs.kotlin.gradle.plugin)
}

gradlePlugin {
    plugins {
        register("kotlinLibrary") {
            id = "adelanto.kotlin.library"
            implementationClass = "com.adelanto.buildlogic.KotlinLibraryConventionPlugin"
        }
        register("androidApplication") {
            id = "adelanto.android.application"
            implementationClass = "com.adelanto.buildlogic.AndroidApplicationConventionPlugin"
        }
        register("androidLibrary") {
            id = "adelanto.android.library"
            implementationClass = "com.adelanto.buildlogic.AndroidLibraryConventionPlugin"
        }
        register("androidCompose") {
            id = "adelanto.android.compose"
            implementationClass = "com.adelanto.buildlogic.AndroidComposeConventionPlugin"
        }
        register("androidHilt") {
            id = "adelanto.android.hilt"
            implementationClass = "com.adelanto.buildlogic.AndroidHiltConventionPlugin"
        }
        register("androidFeature") {
            id = "adelanto.android.feature"
            implementationClass = "com.adelanto.buildlogic.AndroidFeatureConventionPlugin"
        }
    }
}
