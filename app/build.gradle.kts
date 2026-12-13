plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    // alias(libs.plugins.kotlin.compose) // You might have this via libs, or directly
    id("org.jetbrains.kotlin.plugin.compose") // Ensure you have the compose plugin
    alias(libs.plugins.google.android.libraries.mapsplatform.secrets.gradle.plugin)
    id("kotlin-kapt")
}

// Web API base URL (server side reads Neon — credentials never ship in the APK).
// Override with BANGLAGAN_API_BASE_URL env var or -Pbanglagan.apiBaseUrl property.
val apiBaseUrl: String = (
    System.getenv("BANGLAGAN_API_BASE_URL")
        ?: project.findProperty("banglagan.apiBaseUrl")?.toString()
        ?: "https://banglagan.vercel.app"
).trim().trimEnd('/')

android {
    namespace = "com.example.banglagan"
    compileSdk = 36 // আপনি চাইলে আপনার SDK ভার্সন অনুযায়ী পরিবর্তন করতে পারেন

    defaultConfig {
        applicationId = "com.example.banglagan"
        minSdk = 21 // নূন্যতম SDK ভার্সন
        targetSdk = 36 // টার্গেট SDK ভার্সন
        versionCode = 3
        versionName = "1.2.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
        }
        buildConfigField("String", "API_BASE_URL", "\"$apiBaseUrl\"")
    }
    buildTypes {
        getByName("release") { // getByName("release") ব্যবহার করা একটি সাধারণ এবং সঠিক পদ্ধতি
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
        getByName("debug") { // debug build type ও সাধারণত থাকে
            // debug specific configurations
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
        buildConfig = true // BuildConfig ব্যবহারের জন্য
    }
    packaging { // packagingOptions এর নতুন নাম packaging
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
    sourceSets {
        // Room কে export করা schema JSON গুলো migration test-এর asset হিসেবে থাকে
        getByName("androidTest") {
            assets.srcDirs("$projectDir/schemas")
        }
    }
}

kapt {
    arguments {
        arg("room.schemaLocation", "$projectDir/schemas")
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation("androidx.compose.material:material-icons-extended:1.7.8")
    implementation(libs.google.material) // Material Components for Android

    // ViewModel for Compose
    implementation(libs.androidx.lifecycle.viewmodel.compose)

    // Room dependencies
    val roomVersion = "2.7.1"
    implementation("androidx.room:room-runtime:$roomVersion")
    kapt("androidx.room:room-compiler:$roomVersion")
    implementation("androidx.room:room-ktx:$roomVersion")

    // Navigation Compose
    implementation("androidx.navigation:navigation-compose:2.9.0") // সর্বশেষ ভার্সন ব্যবহার করুন

    // Glance dependencies (যদি ব্যবহার করতে চান)
    // implementation("androidx.glance:glance:1.1.1")
    // implementation("androidx.glance:glance-appwidget:1.1.1")


    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation("androidx.room:room-testing:$roomVersion") // MigrationTestHelper
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)
}

