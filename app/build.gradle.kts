plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.ys.calculator"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.ys.calculator"
        minSdk = 24
        targetSdk = 34
        versionCode = 25
        versionName = "2.5"
    }

    buildTypes {
        release {
            // Deliberately unsigned: the release APK is signed on the maintainer's machine so the
            // signing key never enters CI. Gradle emits app-release-unsigned.apk.
            //
            // Shrinking is what makes the app start in under a second. With it off the dex was
            // 38.6 MB - `material-icons-extended` alone is ~10k icon classes, each carrying its
            // path data - and the whole thing had to be mapped, verified and dex2oat-compiled on
            // the device. R8 keeps the eight icons the UI actually references and throws the rest
            // away, which drops the dex to a couple of megabytes.
            isMinifyEnabled = true
            isShrinkResources = true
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

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        compose = true
        // The Appearance page prints its own version; a compile-time constant beats a binder call
        // to the package manager inside the first frame.
        buildConfig = true
    }

    // The APK carries a self-describing dependency blob (Play Core / F-Droid tooling); the app is
    // installed from GitHub releases and never updated through Play, so it is dead weight.
    dependenciesInfo {
        includeInApk = false
        includeInBundle = false
    }

    packaging {
        jniLibs {
            keepDebugSymbols += "**/libandroidx.graphics.path.so"
        }
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2024.09.00")
    implementation(composeBom)

    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.activity:activity-compose:1.9.2")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.6")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.6")

    implementation("androidx.compose.animation:animation")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")

    // Ships the baseline profile that AGP merges from every dependency (Compose, AndroidX) and
    // installs it on the device, so the startup path is AOT-compiled instead of JIT-warmed. Without
    // it the profile only lands on API 31+ installs through the package manager.
    implementation("androidx.profileinstaller:profileinstaller:1.3.1")

    debugImplementation("androidx.compose.ui:ui-tooling")

    testImplementation("junit:junit:4.13.2")
}
