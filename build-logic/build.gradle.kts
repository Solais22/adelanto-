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
            id = "amaranto.kotlin.library"
            implementationClass = "com.amaranto.buildlogic.KotlinLibraryConventionPlugin"
        }
        register("androidApplication") {
            id = "amaranto.android.application"
            implementationClass = "com.amaranto.buildlogic.AndroidApplicationConventionPlugin"
        }
        register("androidLibrary") {
            id = "amaranto.android.library"
            implementationClass = "com.amaranto.buildlogic.AndroidLibraryConventionPlugin"
        }
        register("androidCompose") {
            id = "amaranto.android.compose"
            implementationClass = "com.amaranto.buildlogic.AndroidComposeConventionPlugin"
        }
        register("androidHilt") {
            id = "amaranto.android.hilt"
            implementationClass = "com.amaranto.buildlogic.AndroidHiltConventionPlugin"
        }
        register("androidFeature") {
            id = "amaranto.android.feature"
            implementationClass = "com.amaranto.buildlogic.AndroidFeatureConventionPlugin"
        }
    }
}
