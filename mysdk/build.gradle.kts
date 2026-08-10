plugins {
    alias(libs.plugins.android.library)
    // AGP 9 registers Kotlin built-in; do not also apply org.jetbrains.kotlin.android.
}

android {
    namespace = "com.addsdemo.mysdk"
    compileSdk {
        version = release(36) {
            minorApiLevel = 1
        }
    }

    defaultConfig {
        minSdk = 24

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        consumerProguardFiles("proguard-rules.pro")
    }

    buildTypes {
        release {
            isMinifyEnabled = true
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
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.constraintlayout)

    implementation(platform("com.google.firebase:firebase-bom:33.4.0"))
    implementation("com.google.firebase:firebase-analytics")
    implementation("com.google.firebase:firebase-config")
    implementation("com.google.firebase:firebase-crashlytics")

    implementation("com.intuit.sdp:sdp-android:1.1.1")
    implementation("androidx.browser:browser:1.6.0")
    implementation("com.google.android.gms:play-services-ads:24.9.0")
    implementation("com.facebook.android:audience-network-sdk:6.20.0")
    implementation("com.facebook.android:facebook-android-sdk:18.1.3")
    implementation("com.unity3d.ads:unity-ads:4.16.0")
    implementation("com.github.bumptech.glide:glide:4.16.0")

    implementation("com.google.code.gson:gson:2.13.1")
    implementation("com.squareup.retrofit2:retrofit:3.0.0")
    implementation("com.squareup.retrofit2:converter-gson:3.0.0")
    implementation("com.facebook.shimmer:shimmer:0.5.0")
    implementation("com.android.installreferrer:installreferrer:2.2")

    implementation("com.intuit.ssp:ssp-android:1.1.1")
}
