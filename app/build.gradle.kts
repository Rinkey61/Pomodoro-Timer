

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.example.pomodorotimer"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.pomodorotimer"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables { // Recommended for Compose
            useSupportLibrary = true
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }

    kotlinOptions {
        jvmTarget = "1.8"
    }

    buildFeatures { // Add this block
        compose = true
    }
}

dependencies {
    // Your existing dependencies
    implementation(libs.androidx.core.ktx) // Changed to use version catalog
    implementation(libs.androidx.appcompat) // Changed to use version catalog
    // implementation("com.google.android.material:material:1.11.0") // You can keep this or switch to Material 3
    // implementation("androidx.constraintlayout:constraintlayout:2.1.4") // If you're using Compose, you might not need ConstraintLayout for Views
    implementation(libs.androidx.glance.appwidget)
    // Jetpack Compose dependencies (using the BOM)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3) // For Material Design 3 components
    implementation(libs.androidx.activity.compose) // For ComponentActivity.setContent
    implementation(libs.androidx.lifecycle.runtime.ktx) // For lifecycle-aware components

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom)) // For Compose testing
    androidTestImplementation(libs.androidx.ui.test.junit4)       // For Compose testing
    debugImplementation(libs.androidx.ui.tooling)                // For Compose tooling (like @Preview)
    debugImplementation(libs.androidx.ui.test.manifest)
    implementation(libs.androidx.lifecycle.viewmodel.compose) // For viewModel() delegate
    implementation(libs.androidx.lifecycle.viewmodel.ktx)     // For viewModelScope
// For Compose tooling
}
