plugins {
    alias(libs.plugins.android.application)
    id("com.google.devtools.ksp")
}

android {
    namespace = "com.example.phonebook"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.phonebook"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        viewBinding = true
    }
}

fun ksp(string: String) {}

dependencies {

    implementation(libs.androidx.core.ktx.v1150)

    implementation(libs.androidx.appcompat.v170)

    implementation(libs.androidx.activity.ktx.v193)

    implementation(libs.material.v1120)

    implementation(libs.androidx.recyclerview)

    // Lifecycle и ViewModel
    implementation(libs.androidx.lifecycle.runtime.ktx)

    implementation(libs.androidx.lifecycle.viewmodel.ktx)

    implementation(libs.androidx.lifecycle.viewmodel.savedstate)

    // Корутины
    implementation(libs.kotlinx.coroutines.android)

    // База данных Room
    implementation(libs.androidx.room.runtime)

    implementation(libs.androidx.room.ktx)

    ksp(libs.androidx.room.compiler)
}