plugins {
    // This applies the Android Application plugin to build your app.
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.example.notepad"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.notepad"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    // This block configures different build variants, like 'debug' and 'release'.
    buildTypes {
        release {
            isMinifyEnabled = false // Set to true to shrink your app size for production.
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    // This specifies the Java version compatibility.
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }

    // This is where you enable or disable specific build features.
    buildFeatures {
        viewBinding = true // You need this for the modern View Binding approach.
    }
}

// This is where you declare all the external libraries your app needs.
dependencies {
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)
    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
}