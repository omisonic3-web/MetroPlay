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
        versionCode = providers.gradleProperty("metroplayVersionCode").orElse("157").get().toInt()
        versionName = providers.gradleProperty("metroplayVersionName").orElse("0.1.0").get()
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

    signingConfigs {
        create("release") {
            val keystorePath = System.getenv("METROPLAY_KEYSTORE_PATH")
            if (!keystorePath.isNullOrBlank()) {
                storeFile = file(keystorePath)
                storePassword = System.getenv("METROPLAY_KEYSTORE_PASSWORD")
                keyAlias = System.getenv("METROPLAY_KEY_ALIAS")
                keyPassword = System.getenv("METROPLAY_KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        getByName("release") {
            signingConfig = signingConfigs.getByName("release")
            isMinifyEnabled = false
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
    implementation("androidx.compose.ui:ui:1.9.4")
    implementation("androidx.compose.foundation:foundation:1.9.4")
    implementation("androidx.compose.material3:material3:1.4.0")
    implementation(libs.ktor.client.okhttp)
    implementation("com.github.MetrolistGroup.innertubex:innertubex:v0.14.0")
    implementation(libs.media3.exoplayer)
    implementation(libs.media3.session)
}
