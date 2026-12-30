import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
}

val releasePropsFile = rootProject.file("release.properties")
val releaseProps = Properties().apply {
    if (releasePropsFile.exists()) {
        releasePropsFile.inputStream().use { load(it) }
    }
}

val playReleasePropsFile = rootProject.file("play-release.properties")
val playReleaseProps = Properties().apply {
    if (playReleasePropsFile.exists()) {
        playReleasePropsFile.inputStream().use { load(it) }
    }
}

android {
    namespace = "com.rafyvitto.MotoFoldcher"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.rafyvitto.MotoFoldcher"
        minSdk = 29
        targetSdk = 35
        versionCode = 44
        versionName = "1.7.14"
    }

    androidResources {
        localeFilters += listOf("en", "es", "pt-rBR", "fr", "de", "it", "ja", "ko", "zh-rCN", "hi")
    }

    signingConfigs {
        if (releasePropsFile.exists()) {
            create("release") {
                storeFile = rootProject.file(releaseProps.getProperty("storeFile", "release.keystore"))
                storePassword = releaseProps.getProperty("storePassword")
                keyAlias = releaseProps.getProperty("keyAlias")
                keyPassword = releaseProps.getProperty("keyPassword")
                enableV1Signing = true
                enableV2Signing = true
                enableV3Signing = true
                enableV4Signing = true
            }
        }
        if (playReleasePropsFile.exists()) {
            create("playRelease") {
                storeFile = rootProject.file(playReleaseProps.getProperty("storeFile", "play-upload.keystore"))
                storePassword = playReleaseProps.getProperty("storePassword")
                keyAlias = playReleaseProps.getProperty("keyAlias")
                keyPassword = playReleaseProps.getProperty("keyPassword")
                enableV1Signing = true
                enableV2Signing = true
                enableV3Signing = true
                enableV4Signing = true
            }
        }
    }

    flavorDimensions += "distribution"
    productFlavors {
        create("github") {
            dimension = "distribution"
            isDefault = true
            signingConfig = signingConfigs.findByName("release") ?: signingConfigs.getByName("debug")
            buildConfigField("boolean", "ENABLE_GITHUB_UPDATER", "true")
            buildConfigField("boolean", "ENABLE_ACCESSIBILITY_FEATURES", "true")
            buildConfigField("boolean", "ALLOW_STORAGE_WALLPAPER_READ", "true")
        }
        create("play") {
            dimension = "distribution"
            applicationId = "com.rafyvitto.launchermaterialplus"
            targetSdk = 36
            signingConfig = signingConfigs.findByName("playRelease")
                ?: signingConfigs.findByName("release")
                ?: signingConfigs.getByName("debug")
            buildConfigField("boolean", "ENABLE_GITHUB_UPDATER", "false")
            buildConfigField("boolean", "ENABLE_ACCESSIBILITY_FEATURES", "false")
            buildConfigField("boolean", "ALLOW_STORAGE_WALLPAPER_READ", "false")
        }
    }

    buildTypes {
        debug {
            signingConfig = signingConfigs.getByName("debug")
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            ndk {
                debugSymbolLevel = "SYMBOL_TABLE"
            }
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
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

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation(platform("androidx.compose:compose-bom:2026.06.00"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.material3:material3:1.5.0")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.graphics:graphics-shapes:1.1.0")
    implementation("androidx.window:window:1.3.0")
    implementation("androidx.datastore:datastore-preferences:1.1.1")
    // Material 3 Frosted & Liquid Glass real-time Compose backdrop blur/refraction (Haze 2)
    implementation("dev.chrisbanes.haze:haze:2.0.1")
    implementation("dev.chrisbanes.haze:haze-blur:2.0.1")
    implementation("dev.chrisbanes.haze:haze-blur-materials:2.0.1")
    implementation("dev.chrisbanes.haze:haze-blur-material3:2.0.1")
    implementation("dev.chrisbanes.haze:haze-glass:2.0.1")
    implementation("dev.chrisbanes.haze:haze-glass-material3:2.0.1")
    testImplementation(libs.junit)
    testImplementation("org.json:json:20240303")
}
