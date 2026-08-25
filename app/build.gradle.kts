plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.ksp)
}

ksp {
    arg(
        "room.schemaLocation",
        "$projectDir/schemas"
    )
}

android {
    namespace = "com.mingzhiyuzi.awai"
    compileSdk {
        version = release(36)
    }

    buildFeatures {
        viewBinding = true
        buildConfig = true
        dataBinding = true
    }

    defaultConfig {
        applicationId = "com.mingzhiyuzi.awai"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            // 启用 代码混淆
            isMinifyEnabled = true
            // 启用 资源压缩
            isShrinkResources = true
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
    sourceSets {
        getByName("androidTest") {
            assets.srcDir("$projectDir/schemas")
        }
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)

    // fragment-ktx
    implementation(libs.androidx.fragment.ktx)

    // recyclerview
    implementation(libs.androidx.recyclerview)

    // glide
    implementation(libs.glide)

    // lifecycle
    implementation(libs.androidx.lifecycle.viewmodel.ktx)

    // swipeRefreshLayout
    implementation(libs.androidx.swiperefreshlayout)

    // network
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.gson)
    implementation(libs.okhttp)
    implementation(libs.okhttp.logging.interceptor)
    implementation(libs.gson)

    // room
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)
    androidTestImplementation(libs.androidx.room.testing)

    // rxjava2
    implementation(libs.rxjava2)
    // rxandroid2
    implementation(libs.rxandroid2)
    // dagger
    implementation(libs.dagger2)
    annotationProcessor(libs.dagger.compiler)
    // leakcanary
    debugImplementation(libs.leakcanary.android)
    // paging
    implementation(libs.androidx.paging.runtime)
    implementation(libs.androidx.room.paging)
    // lifecycle-runtime-ktx
    implementation(libs.androidx.lifecycle.runtime.ktx)
}
