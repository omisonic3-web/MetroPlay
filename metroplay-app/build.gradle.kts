plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.compose.compiler)
}

android {
    namespace = "com.metroplay.app"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.metrolist.music"
        minSdk = 24
        targetSdk = 35
        versionCode = 1
        versionName = "0.1.0"
    }

    flavorDimensions += "device"
    productFlavors {
        create("phone") {
            dimension = "device"
            applicationId = "com.metrolist.music"
            buildConfigField("String", "DEVICE_MODE", "\"phone\"")
        }
        create("tv") {
            dimension = "device"
            applicationId = "com.metrolist.music.tv"
            buildConfigField("String", "DEVICE_MODE", "\"tv\"")
        }
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    implementation(libs.activity)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.foundation)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.ktor.client.okhttp)
    implementation("com.github.MetrolistGroup.innertubex:innertubex:v0.14.0")
    implementation(libs.media3.exoplayer)
    implementation(libs.media3.session)
    debugImplementation(libs.androidx.compose.ui.tooling)
}
