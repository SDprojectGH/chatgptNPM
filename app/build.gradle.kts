plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.sdprojectgh.chatgptnpm"
    compileSdk = 37
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
    defaultConfig {
        applicationId = "com.sdprojectgh.chatgptnpm"
        minSdk = 26
        targetSdk = 35
        versionCode = 9
        versionName = "1.0.8"
    }
    signingConfigs {
        create("release") {
            val storePath = System.getenv("ANDROID_KEYSTORE_PATH")
            if (!storePath.isNullOrBlank()) {
                storeFile = file(storePath)
                storePassword = System.getenv("ANDROID_KEYSTORE_PASSWORD")
                keyAlias = System.getenv("ANDROID_KEY_ALIAS")
                keyPassword = System.getenv("ANDROID_KEY_PASSWORD")
            }
        }
    }
    buildTypes {
        getByName("release") {
            val hasSigningKey = !System.getenv("ANDROID_KEYSTORE_PATH").isNullOrBlank()
            if (hasSigningKey) signingConfig = signingConfigs.getByName("release")
            isMinifyEnabled = false
        }
    }
}
dependencies {
    constraints {
        implementation("org.jetbrains.kotlin:kotlin-stdlib:2.2.21") {
            version { strictly("2.2.21") }
        }
    }
    implementation("androidx.documentfile:documentfile:1.0.1")
    implementation("com.flyfishxu:kadb:2.1.2")
}
