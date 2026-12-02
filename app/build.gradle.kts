plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

val envKeystore: String? = System.getenv("KEYSTORE_FILE")?.takeIf { it.isNotBlank() }
val releaseKeystore = layout.buildDirectory.file("ci/asanteman-release.keystore")

android {
    namespace = "gh.asanteman.launcher"
    compileSdk {
        // Compose 1.12 needs API 37 to compile. targetSdk stays 36.
        version = release(37) {
            minorApiLevel = 2
        }
    }

    defaultConfig {
        applicationId = "gh.asanteman.launcher"
        minSdk = 26
        targetSdk = 36
        versionCode = 13
        versionName = "0.2.10"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
        }
    }

    signingConfigs {
        create("release") {
            if (envKeystore != null) {
                storeFile = file(envKeystore)
                storePassword = System.getenv("KEYSTORE_PASSWORD") ?: "android"
                keyAlias = System.getenv("KEY_ALIAS") ?: "ci"
                keyPassword = System.getenv("KEY_PASSWORD") ?: storePassword
            } else {
                storeFile = releaseKeystore.get().asFile
                storePassword = "android"
                keyAlias = "ci"
                keyPassword = "android"
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            isShrinkResources = false
            signingConfig = signingConfigs.getByName("release")
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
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
        }
    }

    testOptions {
        unitTests.isReturnDefaultValues = true
    }
}

val ensureReleaseKeystore = tasks.register<Exec>("ensureReleaseKeystore") {
    val out = releaseKeystore.get().asFile
    onlyIf { envKeystore == null && !out.exists() }
    doFirst { out.parentFile.mkdirs() }
    commandLine(
        "keytool",
        "-genkeypair",
        "-keystore", out.absolutePath,
        "-alias", "ci",
        "-keyalg", "RSA",
        "-keysize", "2048",
        "-validity", "10000",
        "-storepass", "android",
        "-keypass", "android",
        "-dname", "CN=Asanteman, OU=Launcher, O=Asanteman, C=GH",
    )
}

tasks.configureEach {
    if (name == "packageRelease" ||
        name == "bundleRelease" ||
        name == "signReleaseBundle" ||
        name == "packageReleaseBundle" ||
        name == "produceReleaseBundleIdeListingFile"
    ) {
        dependsOn(ensureReleaseKeystore)
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.activity.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.viewmodel.ktx)
    implementation(libs.androidx.splash)
    implementation(libs.kotlinx.coroutines.android)

    implementation(platform(libs.compose.bom))
    implementation(libs.compose.ui)
    implementation(libs.compose.ui.graphics)
    implementation(libs.compose.foundation)
    implementation(libs.compose.material3)
    implementation(libs.compose.ui.tooling.preview)
    debugImplementation(libs.compose.ui.tooling)

    testImplementation(libs.junit)
}
