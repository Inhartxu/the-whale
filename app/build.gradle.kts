plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

// Versión de la app. Súbela en cada release (vX.Y.Z en Git).
val appVersionCode = 10
val appVersionName = "0.10"

android {
    namespace = "com.inhartxu.cuidapersonajes"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.inhartxu.cuidapersonajes"
        minSdk = 26
        targetSdk = 35
        versionCode = appVersionCode
        versionName = appVersionName
    }

    // La firma se configura en CI con secretos de GitHub (nunca en el repositorio).
    // Todas las versiones deben estar firmadas con la misma clave para poder actualizarse.
    signingConfigs {
        create("release") {
            val ksPath = System.getenv("CUIDA_KEYSTORE_PATH")
            if (ksPath != null) {
                storeFile = file(ksPath)
                storePassword = System.getenv("CUIDA_KEYSTORE_PASSWORD")
                keyAlias = System.getenv("CUIDA_KEY_ALIAS")?.takeIf { it.isNotBlank() } ?: "cuida"
                keyPassword = System.getenv("CUIDA_KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("release")
        }
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2024.09.03")
    implementation(composeBom)
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.activity:activity-compose:1.9.2")
    // Comprobar y descargar actualizaciones desde GitHub
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
}
