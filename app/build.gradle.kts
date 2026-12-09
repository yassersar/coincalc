import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

// Signing: the release build must use your own release key. Bazaar rejects a
// package signed with the Android debug key, so this build has no fallback to
// the debug key. Give the key in keystore.properties (see
// keystore.properties.example) or in the environment: KEYSTORE_FILE,
// KEYSTORE_PASSWORD, KEY_ALIAS, KEY_PASSWORD.
val keystoreProperties = Properties().apply {
    val file = rootProject.file("keystore.properties")
    if (file.exists()) file.inputStream().use { load(it) }
}

fun signingSetting(property: String, env: String): String? =
    keystoreProperties.getProperty(property)?.takeIf { it.isNotBlank() }
        ?: System.getenv(env)?.takeIf { it.isNotBlank() }

val keystorePath = signingSetting("storeFile", "KEYSTORE_FILE")
val hasReleaseKeystore = keystorePath != null && file(keystorePath).exists()

android {
    namespace = "ir.coincalc"
    compileSdk = 34

    defaultConfig {
        applicationId = "ir.coincalc"
        minSdk = 24
        targetSdk = 34
        versionCode = System.getenv("VERSION_CODE")?.toIntOrNull() ?: 1
        versionName = System.getenv("VERSION_NAME") ?: "1.0"
    }

    if (hasReleaseKeystore) {
        signingConfigs {
            create("release") {
                storeFile = file(keystorePath!!)
                storePassword = signingSetting("storePassword", "KEYSTORE_PASSWORD")
                keyAlias = signingSetting("keyAlias", "KEY_ALIAS") ?: "coincalc"
                keyPassword = signingSetting("keyPassword", "KEY_PASSWORD")
                    ?: signingSetting("storePassword", "KEYSTORE_PASSWORD")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            signingConfig = if (hasReleaseKeystore) signingConfigs.getByName("release") else null
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}

// Stop a release build early when there is no release key, instead of
// producing an APK that the store rejects.
tasks.matching { it.name == "assembleRelease" || it.name == "bundleRelease" }.configureEach {
    doFirst {
        if (!hasReleaseKeystore) {
            throw org.gradle.api.GradleException(
                "No release key found. Bazaar rejects APKs signed with the debug key. " +
                    "Create keystore.properties (see keystore.properties.example) " +
                    "or set KEYSTORE_FILE, KEYSTORE_PASSWORD, KEY_ALIAS and KEY_PASSWORD."
            )
        }
    }
}
