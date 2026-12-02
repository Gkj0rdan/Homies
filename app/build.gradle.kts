plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.ksp)
    alias(libs.plugins.hilt.android)
}

android {
    namespace = "com.homies.men"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.homies.men"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    flavorDimensions += "environment"
    productFlavors {
        create("demo") {
            dimension = "environment"
            buildConfigField("Boolean", "OFFLINE_DEMO_DEFAULT", "true")
            buildConfigField("String", "API_BASE_URL", "\"https://api.homies.support/api/\"")
            buildConfigField("String", "SOCKET_BASE_URL", "\"https://api.homies.support\"")
            buildConfigField("Boolean", "DEV_AUTH_BYPASS_TOKEN", "true")
        }
        create("live") {
            dimension = "environment"
            buildConfigField("Boolean", "OFFLINE_DEMO_DEFAULT", "false")
            val apiBaseUrl = (project.findProperty("HOMIES_API_BASE_URL") as? String)
                ?.trimEnd('/')
                ?.let { if (it.endsWith("/api")) "$it/" else "$it/api/" }
                ?: "http://10.0.2.2:4000/api/"
            val socketBaseUrl = apiBaseUrl.removeSuffix("/api/").removeSuffix("/")
            buildConfigField("String", "API_BASE_URL", "\"$apiBaseUrl\"")
            buildConfigField("String", "SOCKET_BASE_URL", "\"$socketBaseUrl\"")
            val devAuthBypass = (project.findProperty("HOMIES_DEV_AUTH_BYPASS") as? String)
                ?.equals("false", ignoreCase = true)
                ?.not()
                ?: true
            buildConfigField("Boolean", "DEV_AUTH_BYPASS_TOKEN", devAuthBypass.toString())
        }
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
        compose = true
        buildConfig = true
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.extended)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)

    // Navigation & Hilt
    implementation(libs.androidx.navigation.compose)
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    implementation(libs.androidx.hilt.navigation.compose)

    // Networking & Real-time
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.gson)
    implementation(libs.okhttp.logging)
    implementation(libs.gson)
    implementation(libs.socket.io.client) {
        exclude(group = "org.json", module = "json")
    }

    // Storage
    implementation(libs.androidx.datastore.preferences)

    // CameraX & Media3
    implementation(libs.androidx.camera.core)
    implementation(libs.androidx.camera.camera2)
    implementation(libs.androidx.camera.lifecycle)
    implementation(libs.androidx.camera.view)
    implementation(libs.androidx.media3.exoplayer)
    implementation(libs.androidx.media3.ui)

    // Coil & Lottie
    implementation(libs.coil.compose)
    implementation(libs.lottie.compose)

    // Auth & Credential Manager
    implementation(libs.androidx.credentials)
    implementation(libs.androidx.credentials.play.services)
    implementation(libs.googleid)

    // Payments (Razorpay)
    implementation("com.razorpay:checkout:1.6.41")

    testImplementation(libs.junit)
    testImplementation("com.squareup.okhttp3:mockwebserver:4.12.0")
    testImplementation("io.mockk:mockk:1.13.10")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.8.0")
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}
