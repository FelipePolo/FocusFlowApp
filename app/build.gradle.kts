plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.focusflow.hilt)
    alias(libs.plugins.focusflow.ksp)
}

android {
    namespace = "com.fpstudio.focusflow"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.fpstudio.focusflow"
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
    kotlinOptions {
        jvmTarget = "11"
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
    implementation("androidx.compose.material:material-icons-extended")
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)

    // FocusFlow MVP Dependencies
    implementation(libs.focusflow.hilt.android)
    ksp(libs.focusflow.hilt.compiler)
    implementation(libs.focusflow.hilt.navigation.compose)

    implementation(libs.focusflow.room.runtime)
    implementation(libs.focusflow.room.ktx)
    ksp(libs.focusflow.room.compiler)

    implementation(libs.focusflow.retrofit)
    implementation(libs.focusflow.retrofit.converter.gson)
    implementation(libs.focusflow.okhttp)
    implementation(libs.focusflow.okhttp.logging)

    implementation(libs.focusflow.coroutines.android)
    implementation(libs.focusflow.navigation.compose)
}