plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.example.ternakku"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.ternakku"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = false
            }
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
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
    // 1. Retrofit & Gson Converter (Koneksi ke REST API Node.js)
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")

    // 2. OkHttp Logging Interceptor (Untuk melihat log request/response API di Logcat)
    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")

    // 3. Navigation Compose (Perpindahan antar layar Login, Register, Home, Form)
    implementation("androidx.navigation:navigation-compose:2.8.5")

    // 4. Lifecycle ViewModel & Runtime Compose (Untuk arsitektur MVVM & StateFlow)
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.7")

    // 5. DataStore Preferences (Menyimpan token JWT dengan aman)
    implementation("androidx.datastore:datastore-preferences:1.1.1")

    // 6. Material Icons Extended (Ikon tambahan seperti Search, Logout, Add, Edit, Delete)
    implementation("androidx.compose.material:material-icons-extended:1.7.6")
}