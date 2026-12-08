plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
    alias(libs.plugins.room)
}

/**
 * VERSION holds X.Y.Z or X.Y.Z-rc.N. versionCode = X*10000 + Y*100 + Z, and for a release
 * candidate X*10000 + Y*100 + Z - 100 + N (so 2.0.0-rc.1 = 19901 < 2.0.0 = 20000).
 */
fun versionCodeOf(version: String): Int {
    val match = Regex("""(\d+)\.(\d+)\.(\d+)(?:-rc\.(\d+))?""").matchEntire(version)
        ?: throw GradleException("VERSION mal formé : « $version » (attendu X.Y.Z ou X.Y.Z-rc.N)")
    val (x, y, z, rc) = match.destructured
    if (y.toInt() > 99 || z.toInt() > 99 || (rc.isNotEmpty() && rc.toInt() !in 1..99)) {
        throw GradleException("VERSION hors bornes : « $version » (Y, Z ≤ 99 ; 1 ≤ N ≤ 99)")
    }
    val base = x.toInt() * 10000 + y.toInt() * 100 + z.toInt()
    return if (rc.isEmpty()) base else base - 100 + rc.toInt()
}

val appVersionName = rootProject.file("VERSION").readText().trim()
val appVersionCode = versionCodeOf(appVersionName)

// Release signing only when CI provides a keystore; otherwise assembleRelease is unsigned.
val keystorePath: String? = System.getenv("ANDROID_KEYSTORE_PATH")
val hasReleaseSigning = keystorePath != null && file(keystorePath).isFile

kotlin {
    jvmToolchain(21)
}

room3 {
    schemaDirectory("$projectDir/schemas")
}

android {
    namespace = "com.karelisio.mijote"
    // Compose 1.13 / Material 3 1.5 require compileSdk 37.1+; AGP downloads the platform if missing.
    compileSdk {
        version = release(37) { minorApiLevel = 2 }
    }

    defaultConfig {
        applicationId = "com.karelisio.mijote"
        minSdk = 24
        // Phones are ARM: x86 native code (ML Kit OCR) would only add ~10 MB for emulators.
        ndk { abiFilters += listOf("arm64-v8a", "armeabi-v7a") }
        targetSdk = 37
        versionCode = appVersionCode
        versionName = appVersionName
    }

    signingConfigs {
        if (hasReleaseSigning) {
            create("release") {
                storeFile = file(keystorePath!!)
                storePassword = System.getenv("ANDROID_KEYSTORE_PASSWORD")
                keyAlias = System.getenv("ANDROID_KEY_ALIAS")
                keyPassword = System.getenv("ANDROID_KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            if (hasReleaseSigning) signingConfig = signingConfigs.getByName("release")
        }
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    // Native libraries compressed in the APK (ML Kit's text recognition alone is ~40 MB
    // uncompressed for the four ABIs): a much smaller download, the device ABI extracted at install.
    packaging {
        jniLibs.useLegacyPackaging = true
    }

    testOptions {
        unitTests.isIncludeAndroidResources = true
    }

    lint {
        abortOnError = true
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.core.splashscreen)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.coil.compose)
    implementation(libs.androidx.exifinterface)
    implementation(libs.materialkolor)
    implementation(libs.androidx.room.runtime)
    ksp(libs.androidx.room.compiler)
    implementation(libs.androidx.sqlite.bundled)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.jsoup)
    implementation(libs.okhttp)
    implementation(libs.mlkit.text.recognition)
    implementation(libs.androidx.work.runtime)
    implementation(libs.androidx.glance.appwidget)
    implementation(libs.androidx.glance.material3)
    implementation(libs.androidx.appcompat)

    testImplementation(libs.junit)
    testImplementation(libs.androidx.sqlite.bundled.jvm)
    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.test.core)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.okhttp.mockwebserver)
    testImplementation(libs.okhttp.tls)
    testImplementation(libs.androidx.work.testing)
    testImplementation(platform(libs.androidx.compose.bom))
    testImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}

// Robolectric runs on the host JVM: the bundled SQLite must come from its JVM build (natives for
// Linux, macOS, Windows), not from the Android one whose libraries only load on a device.
configurations.matching { it.name.endsWith("UnitTestRuntimeClasspath") }.configureEach {
    exclude(group = "androidx.sqlite", module = "sqlite-bundled-android")
}
