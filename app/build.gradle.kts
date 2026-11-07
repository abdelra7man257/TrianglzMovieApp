import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.google.gms.google.services)
}

val localProperties =
    Properties().apply {
        val file = rootProject.file("local.properties")
        if (file.exists()) file.inputStream().use(::load)
    }

android {
    namespace = "com.trianglz.movieapp"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.trianglz.movieapp"
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        buildConfigField("String", "TMDB_IMAGE_BASE_URL", "\"https://image.tmdb.org/t/p/\"")
        buildConfigField("String", "TMDB_ACCESS_TOKEN", "\"${localProperties.getProperty("TMDB_ACCESS_TOKEN", "")}\"")
    }

    flavorDimensions += "source"
    productFlavors {
        create("tmdb") {
            dimension = "source"
            buildConfigField("String", "API_SOURCE", "\"TMDB\"")
            buildConfigField("String", "API_BASE_URL", "\"https://api.themoviedb.org/3/\"")
        }
        create("customTrianglzApi") {
            dimension = "source"
            versionNameSuffix = "-customTrianglzApi"
            val customApiUrl = localProperties.getProperty("CUSTOM_TRIANGLZ_API_BASE_URL", "http://10.0.2.2:8081/")
            buildConfigField("String", "API_SOURCE", "\"CUSTOM_TRIANGLZ_API\"")
            buildConfigField("String", "API_BASE_URL", "\"$customApiUrl\"")
        }
    }

    buildTypes {
        release {
            // Local testing only: lets a release build be installed. Never set this for a real release.
            if (localProperties.getProperty("SIGN_RELEASE_WITH_DEBUG_KEY") == "true") {
                signingConfig = signingConfigs.getByName("debug")
            }
            optimization {
                enable = true
                isMinifyEnabled = true
                isShrinkResources = true
                keepRules {
                    files.add(file("proguard-rules.pro"))
                }
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    implementation(project(":domain"))
    implementation(project(":data"))

    implementation(platform(libs.koin.bom))
    implementation(libs.koin.android)
    implementation(libs.koin.compose)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.navigation.compose)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.paging.compose)
    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.core.splashscreen)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.extended)
    implementation(libs.firebase.messaging)
    implementation(libs.androidx.work.runtime)
    implementation(libs.coil.compose)
    implementation(libs.coil.network.ktor)
    implementation(platform(libs.ktor.bom))
    implementation(libs.ktor.client.okhttp)

    testImplementation(libs.bundles.unit.test)
    testImplementation(libs.turbine)
    testImplementation(libs.robolectric)

    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)

    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}
