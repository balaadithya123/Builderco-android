import java.io.FileInputStream
import java.util.Properties
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
}

// Release builds must be signed with the real upload key (RELEASE_* env vars / CI secrets).
// Set ALLOW_DEBUG_SIGNED_RELEASE=true (or -PallowDebugSignedRelease=true) only for throwaway test installs.
val allowDebugSignedRelease: Boolean =
    System.getenv("ALLOW_DEBUG_SIGNED_RELEASE") == "true" ||
        project.findProperty("allowDebugSignedRelease") == "true"
val hasReleaseKey: Boolean = !System.getenv("RELEASE_STORE_FILE").isNullOrBlank()

android {
    namespace = "com.balaadithya123.app1"
    compileSdk = 36

    // Load local.properties for secrets
    val localProperties = Properties()
    val localPropertiesFile = file("local.properties")
    if (localPropertiesFile.exists()) {
        localProperties.load(FileInputStream(localPropertiesFile))
    }

    val supabaseUrl = localProperties.getProperty("supabase.url", "https://mjwuksdnbewdayhssacc.supabase.co")
    val supabaseKey = localProperties.getProperty("supabase.key", "sb_publishable__ULoko5SRRH7WMIsO9ydkw_ZV18Nu3w")
    val vercelUrl = localProperties.getProperty("vercel.url", "https://builderco.vercel.app")

    defaultConfig {
        applicationId = "com.builderco.app"
        minSdk = 26
        targetSdk = 36
        versionCode = 3
        versionName = "1.1"
        buildConfigField("String", "VERCEL_BASE_URL", "\"$vercelUrl\"")
        buildConfigField("String", "SUPABASE_URL", "\"$supabaseUrl\"")
        buildConfigField("String", "SUPABASE_PUBLISHABLE_KEY", "\"$supabaseKey\"")
        // Phone OTP ships dark. Flip builderco.phoneOtp=true in local.properties (and
        // REQUIRE_PHONE_OTP on the server) after launch; no rebuild of logic needed.
        buildConfigField(
            "boolean",
            "REQUIRE_PHONE_OTP",
            (localProperties.getProperty("builderco.phoneOtp", "false")).toBoolean().toString()
        )
    }

    signingConfigs {
        create("debugConfig") {
            storeFile = file("${rootDir}/debug.keystore")
            storePassword = "android"
            keyAlias = "androiddebugkey"
            keyPassword = "android"
        }
        create("release") {
            if (hasReleaseKey) {
                storeFile = file(System.getenv("RELEASE_STORE_FILE"))
                storePassword = System.getenv("RELEASE_STORE_PASSWORD")
                keyAlias = System.getenv("RELEASE_KEY_ALIAS")
                keyPassword = System.getenv("RELEASE_KEY_PASSWORD")
            } else if (allowDebugSignedRelease) {
                storeFile = file("${rootDir}/debug.keystore")
                storePassword = "android"
                keyAlias = "androiddebugkey"
                keyPassword = "android"
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            signingConfig = signingConfigs.getByName("release")
        }
        debug {
            signingConfig = signingConfigs.getByName("debugConfig")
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
}

// Fail fast instead of silently shipping a release signed with the public debug key.
gradle.taskGraph.whenReady {
    val releaseRequested = allTasks.any { task ->
        task.name.contains("Release", ignoreCase = true) &&
            (task.name.startsWith("assemble") || task.name.startsWith("bundle") || task.name.startsWith("package"))
    }
    if (releaseRequested && !hasReleaseKey && !allowDebugSignedRelease) {
        throw GradleException(
            "Release build needs RELEASE_STORE_FILE, RELEASE_STORE_PASSWORD, RELEASE_KEY_ALIAS and " +
                "RELEASE_KEY_PASSWORD. For a throwaway test install only, set ALLOW_DEBUG_SIGNED_RELEASE=true."
        )
    }
}

tasks.withType<KotlinCompile> {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.material.icons.extended)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.okhttp)
    testImplementation(libs.junit)
}
