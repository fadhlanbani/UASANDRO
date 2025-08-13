plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    id("org.jetbrains.kotlin.kapt")
    alias(libs.plugins.google.services)
    alias(libs.plugins.firebase.crashlytics)
}

android {
    namespace = "edu.fadhlan.uasandro"
    compileSdk = 35

    defaultConfig {
        applicationId = "edu.fadhlan.uasandro"
        minSdk = 24
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        // BuildConfig fields to configure PDDikti API without code changes
        val pddiktiBaseUrl = (project.findProperty("PDDIKTI_BASE_URL") as String?) ?: "https://api.ptsdikti.kemdikbud.go.id/"
        val pddiktiApiKey = (project.findProperty("PDDIKTI_API_KEY") as String?) ?: ""
        val usePddikti = (project.findProperty("USE_PDDIKTI") as String?)?.toBoolean() ?: false
        buildConfigField("String", "PDDIKTI_BASE_URL", "\"$pddiktiBaseUrl\"")
        buildConfigField("String", "PDDIKTI_API_KEY", "\"$pddiktiApiKey\"")
        buildConfigField("boolean", "USE_PDDIKTI", usePddikti.toString())
        // Default path; sesuaikan sesuai dokumentasi PDDikti
        buildConfigField("String", "PDDIKTI_STUDENT_PATH", "\"v1/student/\"")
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
        viewBinding = true
        buildConfig = true
    }
}

dependencies {
    // AndroidX
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.recyclerview)
    implementation(libs.androidx.splashscreen)

    // Coroutines & Lifecycle
    implementation(libs.coroutines.android)
    implementation(libs.lifecycle.viewmodel.ktx)
    implementation(libs.lifecycle.runtime.ktx)
    implementation(libs.lifecycle.livedata.ktx)

    // Networking
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.gson)
    implementation(libs.okhttp.logging)
    implementation(libs.gson)

    // Room
    implementation(libs.room.runtime)
    implementation(libs.room.ktx)
    kapt(libs.room.compiler)

    // Firebase (BOM)
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.analytics.ktx)
    implementation(libs.firebase.crashlytics.ktx)

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}

// Disable Google Services tasks if google-services.json is not present to allow local builds
val googleServicesJson = file("google-services.json")
if (!googleServicesJson.exists()) {
    logger.warn("google-services.json not found; disabling Google Services tasks for this build.")
    tasks.matching { it.name.contains("GoogleServices") }.configureEach {
        enabled = false
    }
}