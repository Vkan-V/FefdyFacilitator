plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("com.google.gms.google-services")
}

android {
    namespace = "com.VKANVSolutionsPrivatedLimited.FefdyTeachers"
    compileSdk = 36

//    storePassword 'Fefdy123'
//    keyAlias 'key0'
//    keyPassword 'Fefdy123'

    defaultConfig {
        applicationId = "com.VKANVSolutionsPrivatedLimited.FefdyTeachers"
        minSdk = 24
        targetSdk = 36
        versionCode = 26
        versionName = "26.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    viewBinding {
        enable = true
    }

    buildFeatures {
        buildConfig = true
        dataBinding  = true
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
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
    kotlinOptions {
        jvmTarget = "1.8"
    }
}

dependencies {

    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("com.google.android.material:material:1.12.0")
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")
//    implementation("androidx.activity:activity:1.13.0")
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.2.1")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.6.1")

    //Viewbinding library
    implementation ("com.android.databinding:viewbinding:8.6.0")

    //Lottie Library
    implementation ("com.airbnb.android:lottie:6.0.0")
    implementation("com.google.android.material:material:1.12.0")

    implementation ("com.google.code.gson:gson:2.10.1")

    // Retrofit
    implementation ("com.squareup.retrofit2:retrofit:2.9.0")

    // Gson Converter (if you're using Gson for JSON serialization/deserialization)
    implementation ("com.squareup.retrofit2:converter-gson:2.9.0")

    //Image library - Glide
    implementation ("com.github.bumptech.glide:glide:4.16.0")

    //For Url downloading
    implementation ("com.squareup.okhttp3:okhttp:5.0.0-alpha.2")

    // okhttp3 library
    implementation("com.squareup.okhttp3:logging-interceptor:5.0.0-alpha.11")

    //coil kotlin image fetching library
    implementation("io.coil-kt:coil-compose:2.6.0")

    implementation("androidx.activity:activity-ktx:1.7.0") // or newer; 1.7.0 is the minimum that fixes this

    implementation ("androidx.lifecycle:lifecycle-viewmodel-ktx:2.8.4")
    implementation ("androidx.lifecycle:lifecycle-livedata-ktx:2.8.4")

    //firebase related dependencies
    implementation(platform("com.google.firebase:firebase-bom:33.1.2"))
    implementation("com.google.firebase:firebase-analytics")
    implementation("com.google.firebase:firebase-auth")
    implementation("com.google.firebase:firebase-auth:23.0.0")
    implementation("com.firebaseui:firebase-ui-auth:8.0.2")
    implementation ("com.google.firebase:firebase-messaging:24.0.1")
    implementation ("com.google.firebase:firebase-core:21.1.1")

    //In-App update dependencies
    implementation("com.google.android.play:app-update:2.1.0")
    implementation("com.google.android.play:app-update-ktx:2.1.0")

    implementation("androidx.swiperefreshlayout:swiperefreshlayout:1.1.0")

}