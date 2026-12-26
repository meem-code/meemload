plugins {
    id("com.android.application")
    id("com.chaquo.python")
}

android {
    namespace = "io.github.meemcode.meemload"
    compileSdk = 36
    defaultConfig {
        applicationId = "io.github.meemcode.meemload"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "0.1"
        // Phones only. Add -Pemulator to build for an x86_64 emulator as well.
        ndk { abiFilters += listOf("arm64-v8a", "armeabi-v7a") + (if (project.hasProperty("emulator")) listOf("x86_64") else listOf()) }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

chaquopy {
    defaultConfig {
        version = "3.11"
        pip { install("yt-dlp==2026.12.12") }
    }
}
