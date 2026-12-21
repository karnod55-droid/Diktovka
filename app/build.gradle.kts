plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "uz.karnod.diktovka"
    compileSdk = 35
    defaultConfig {
        applicationId = "uz.karnod.diktovka"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
    }
}
