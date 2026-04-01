import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
}

fun prop(name: String): String = providers.gradleProperty(name).orNull ?: System.getenv(name) ?: ""

fun quoted(value: String): String = "\"${value.replace("\\", "\\\\").replace("\"", "\\\"")}\""

val localProps = Properties()
rootProject.file("local.properties").takeIf { it.exists() }?.inputStream()?.use { localProps.load(it) }

android {
    namespace = "com.maskenapp2"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.maskenapp2"
        minSdk = 24
        targetSdk = 35
        versionCode = 2
        versionName = "1.0.1"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
        }

        buildConfigField("String", "FIREBASE_API_KEY", quoted(prop("FIREBASE_API_KEY")))
        buildConfigField("String", "FIREBASE_APP_ID", quoted(prop("FIREBASE_APP_ID")))
        buildConfigField("String", "FIREBASE_PROJECT_ID", quoted(prop("FIREBASE_PROJECT_ID")))
        buildConfigField("String", "FIREBASE_STORAGE_BUCKET", quoted(prop("FIREBASE_STORAGE_BUCKET")))
        buildConfigField("String", "FIREBASE_GCM_SENDER_ID", quoted(prop("FIREBASE_GCM_SENDER_ID")))
        buildConfigField("String", "FIREBASE_WEB_CLIENT_ID", quoted(prop("FIREBASE_WEB_CLIENT_ID")))
        buildConfigField("String", "API_HOST", quoted(prop("API_HOST")))
        buildConfigField("String", "TLS_PIN_PRIMARY", quoted(prop("TLS_PIN_PRIMARY")))
        buildConfigField("String", "TLS_PIN_BACKUP", quoted(prop("TLS_PIN_BACKUP")))
    }

    signingConfigs {
        create("release") {
            storeFile = rootProject.file("masken-release.jks")
            storePassword = localProps.getProperty("RELEASE_STORE_PASSWORD") ?: ""
            keyAlias = "masken-release"
            keyPassword = localProps.getProperty("RELEASE_KEY_PASSWORD") ?: ""
        }
    }

    buildTypes {
        debug {
            buildConfigField("String", "API_HOST", quoted(prop("API_HOST").ifBlank { "api.maskenapp2.example" }))
            buildConfigField("String", "TLS_PIN_PRIMARY", quoted(prop("TLS_PIN_PRIMARY").ifBlank { "sha256/AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA=" }))
            buildConfigField("String", "TLS_PIN_BACKUP", quoted(prop("TLS_PIN_BACKUP").ifBlank { "sha256/BBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBB=" }))
        }
        release {
            signingConfig = signingConfigs.getByName("release")
            isMinifyEnabled = true
            isShrinkResources = true
            buildConfigField("String", "API_HOST", quoted(prop("API_HOST")))
            buildConfigField("String", "TLS_PIN_PRIMARY", quoted(prop("TLS_PIN_PRIMARY")))
            buildConfigField("String", "TLS_PIN_BACKUP", quoted(prop("TLS_PIN_BACKUP")))
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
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

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
            excludes += "META-INF/versions/9/OSGI-INF/MANIFEST.MF"
        }
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.google.material)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.foundation)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.extended)

    implementation(libs.androidx.paging.runtime)
    implementation(libs.androidx.paging.compose)
    implementation(libs.coil.compose)
    implementation(libs.lottie.compose)
    implementation(libs.media3.exoplayer)
    implementation(libs.media3.ui)
    implementation(libs.androidx.security.crypto)
    implementation(libs.androidx.credentials)
    implementation(libs.androidx.credentials.play.services.auth)
    implementation(libs.androidx.biometric)
    implementation(libs.google.tink.android)
    implementation(libs.bouncycastle.bcprov.jdk15to18)
    implementation(libs.okhttp)
    implementation(libs.okhttp.logging.interceptor)
    implementation(libs.conscrypt.android)
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    implementation(libs.sqlcipher.android)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.kotlinx.coroutines.play.services)

    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.auth)
    implementation(libs.firebase.firestore)
    implementation(libs.firebase.storage)
    implementation(libs.firebase.ml.modeldownloader)
    implementation(libs.firebase.config)
    implementation(libs.play.services.auth)
    implementation(libs.tensorflow.lite)
    implementation(libs.mlkit.image.labeling)

    implementation(libs.androidx.camera.core)
    implementation(libs.androidx.camera.camera2)
    implementation(libs.androidx.camera.lifecycle)
    implementation(libs.androidx.camera.view)
    implementation(libs.mediapipe.tasks.vision)

    testImplementation(libs.junit4)

    debugImplementation(platform(libs.androidx.compose.bom))
    debugImplementation(libs.androidx.compose.ui.tooling)
}


