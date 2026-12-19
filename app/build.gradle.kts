plugins {
    id("com.android.application")
}

android {
    namespace = "repro"
    compileSdk = 36

    defaultConfig {
        applicationId = "repro.datetime"
        minSdk = 26
        targetSdk = 36
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
            signingConfig = signingConfigs.getByName("debug")
        }
    }
}

dependencies {
    implementation("org.jetbrains.kotlinx:kotlinx-datetime:0.9.0")
}
