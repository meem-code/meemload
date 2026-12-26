import java.util.Properties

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
        versionCode = 3
        versionName = "0.3"
        // Phones only. Add -Pemulator to build for an x86_64 emulator as well.
        ndk { abiFilters += listOf("arm64-v8a", "armeabi-v7a") + (if (project.hasProperty("emulator")) listOf("x86_64") else listOf()) }
    }
    // Set MEEMLOAD_KEYSTORE to a properties file with storeFile, keyAlias and password. Never commit it.
    val signing = System.getenv("MEEMLOAD_KEYSTORE")?.let { path -> Properties().apply { file(path).inputStream().use { load(it) } } }
    if (signing != null) {
        signingConfigs.create("release") {
            storeFile = file(signing.getProperty("storeFile"))
            keyAlias = signing.getProperty("keyAlias")
            storePassword = signing.getProperty("password")
            keyPassword = signing.getProperty("password")
        }
        buildTypes.getByName("release").signingConfig = signingConfigs.getByName("release")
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
