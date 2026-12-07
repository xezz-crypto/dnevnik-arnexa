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
        versionCode = 1
        versionName = "1.0"
    }

    signingConfigs {
        val ksPath = System.getenv("DIARY_KEYSTORE")
        if (ksPath != null && file(ksPath).exists()) {
            create("release") {
                storeFile = file(ksPath)
                storePassword = System.getenv("DIARY_KEYSTORE_PASSWORD") ?: ""
                keyAlias = System.getenv("DIARY_KEY_ALIAS") ?: "arnex"
                keyPassword = System.getenv("DIARY_KEY_PASSWORD") ?: ""
            }
        }
    }

    buildTypes {
        debug {
        }
        release {
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
            if (signingConfigs.findByName("release") != null) {
                signingConfig = signingConfigs.getByName("release")
            } else {
                signingConfig = signingConfigs.getByName("debug")
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
