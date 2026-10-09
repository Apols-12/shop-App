plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    id("com.google.devtools.ksp") version "2.3.10"
}

android {
    namespace = "com.apols.shopapp"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.apols.shopapp"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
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
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.material.icons.extended)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)

    // Room
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    //miuix
    implementation(libs.miuix.ui.android)
    // Optional: Add miuix-preference for preference components
    implementation(libs.miuix.preference.android)
    // Optional: Add miuix-icons for more icons
    implementation(libs.miuix.icons.android)
    // Optional: Add miuix-squircle for squircle (smooth rounded corner) shapes
    implementation(libs.miuix.squircle.android)
    // Optional: Add miuix-navigation3-ui for Navigation3 support
    implementation(libs.miuix.navigation3.ui.android)

    // Koin
    implementation(libs.koin.android)
    implementation(libs.koin.androidx.compose)

    //FileKit
    implementation(libs.filekit.core)
    implementation(libs.filekit.dialogs.compose)

    // Coroutines
    implementation(libs.kotlinx.coroutines.android)

    //Vico
    implementation(libs.ui)

    implementation(libs.kotlinx.datetime)

    //Coil
    implementation(libs.coil.compose)
    implementation(libs.coil.network.okhttp)
    implementation(libs.filekit.coil)

    // WorkManager (notifications / reminders module)
    implementation(libs.androidx.work.runtime.ktx)

    // CameraX + ML Kit barcode/QR scanning (used for scan-to-add-product and scan-to-sell)
    implementation(libs.androidx.camera.core)
    implementation(libs.androidx.camera.camera2)
    implementation(libs.androidx.camera.lifecycle)
    implementation(libs.androidx.camera.view)
    implementation(libs.barcode.scanning)

    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}