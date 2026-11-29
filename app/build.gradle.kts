import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "tv.porkmas.app"
    compileSdk = libs.versions.compileSdk.get().toInt()
    compileSdkMinor = 2

    defaultConfig {
        applicationId = "tv.porkmas.app"
        minSdk = libs.versions.minSdk.get().toInt()
        targetSdk = libs.versions.targetSdk.get().toInt()
        versionCode = providers.gradleProperty("porkmasVersionCode").orNull?.toInt()
            ?: libs.versions.appVersionCode.get().toInt()
        versionName = providers.gradleProperty("porkmasVersionName").orNull
            ?: libs.versions.appVersion.get()
    }

    signingConfigs {
        create("sideload") {
            storeFile = file("porkmas-sideload.jks")
            storePassword = "porkmas-sideload"
            keyAlias = "porkmas"
            keyPassword = "porkmas-sideload"
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("sideload")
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
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
        isCoreLibraryDesugaringEnabled = true
    }

    kotlin {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_21)
        }
    }

    packaging {
        resources {
            excludes += setOf(
                "META-INF/LICENSE*",
                "META-INF/NOTICE*",
                "META-INF/AL2.0",
                "META-INF/LGPL2.1",
            )
        }
    }

    lint {
        checkReleaseBuilds = false
        abortOnError = false
    }
}

base {
    archivesName.set("porkmas")
}

dependencies {
    implementation(project(":core"))
    implementation(libs.core.ktx)
    implementation(platform(libs.compose.bom))
    implementation(libs.compose.ui)
    implementation(libs.compose.foundation)
    implementation(libs.compose.animation)
    implementation(libs.compose.ui.tooling.preview)
    implementation(libs.compose.icons)
    implementation(libs.compose.material3)
    implementation(libs.activity.compose)
    implementation(libs.lifecycle.viewmodel.compose)
    implementation(libs.lifecycle.runtime.compose)
    implementation(libs.serialization.json)
    implementation(libs.coroutines.android)
    implementation(libs.datastore)
    implementation(libs.media3.exoplayer)
    implementation(libs.media3.ui)
    implementation(libs.tv.foundation)
    implementation(libs.tv.material)
    coreLibraryDesugaring(libs.desugar)
    debugImplementation(libs.compose.ui.tooling)
}

tasks.register<Copy>("exportApk") {
    group = "distribution"
    description = "Copy the sideload APK to dist/porkmas.apk"
    dependsOn("assembleRelease")
    from(layout.buildDirectory.dir("outputs/apk/release"))
    include("*.apk")
    into(rootProject.layout.projectDirectory.dir("dist"))
    rename { "porkmas.apk" }
    duplicatesStrategy = DuplicatesStrategy.INCLUDE
}