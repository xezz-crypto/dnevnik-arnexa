plugins {
    id("com.android.application")
}

android {
    namespace = "com.arnex.diary"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.arnex.diary"
        minSdk = 26
        targetSdk = 34
        versionCode = 2
        versionName = "2.0"
    }

    signingConfigs {
        create("release") {
            storeFile = file("/home/appuser/ks/diary.keystore")
            storePassword = "arnex2024"
            keyAlias = "arnex"
            keyPassword = "arnex2024"
        }
    }

    buildTypes {
        debug {
            signingConfig = signingConfigs.getByName("release")
        }
        release {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("release")
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
