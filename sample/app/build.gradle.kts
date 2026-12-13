plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "org.openz.plugin.sample"
    compileSdk = 35

    defaultConfig {
        applicationId = "org.openz.plugin.sample"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
    }

    buildFeatures {
        aidl = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    // The AIDL contract lives at the repository root so there is a single copy.
    sourceSets["main"].aidl.srcDirs("../../aidl")
}

dependencies {
    // Nothing: the plugin talks to OpenZ purely through AIDL.
}
