plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.intellias.watchdemo"
    // compileSdk 37 is required by Wear Compose 1.7.2 (owner decision, 2026-12-11).
    compileSdk = 37

    defaultConfig {
        applicationId = "com.intellias.watchdemo"
        minSdk = 34
        targetSdk = 36
        versionCode = 3
        versionName = "1.0.0"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
    }
}

// Debug builds only: the app is distributed as a debug-signed APK, never as a release build.
androidComponents {
    beforeVariants(selector().withBuildType("release")) { variant ->
        variant.enable = false
    }
}

dependencies {
    implementation(libs.androidx.activity.compose)
    implementation(libs.wear.compose.material3)
}
