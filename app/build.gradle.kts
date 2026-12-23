import java.util.Properties
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

// Release ključ: putanja i lozinke su u keystore.properties (u .gitignore, nikad na GitHubu).
// Ako fajla nema, release APK se napravi nepotpisan.
val releaseKeys: Properties? = rootProject.file("keystore.properties")
    .takeIf { it.exists() }
    ?.let { f -> Properties().apply { f.inputStream().use { load(it) } } }

// Footer za razred (posveta i autor). Lokalni fajl, nije na GitHubu (vidi razred.properties.example).
val razred: Properties = Properties().apply {
    rootProject.file("razred.properties").takeIf { it.exists() }?.reader(Charsets.UTF_8)?.use { load(it) }
}
fun javaString(s: String?) = "\"" + (s ?: "").replace("\\", "\\\\").replace("\"", "\\\"") + "\""

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "ba.golkviz"
    compileSdk = 36

    defaultConfig {
        applicationId = "ba.golkviz"
        minSdk = 26          // Android 8.0 i noviji
        targetSdk = 36
        versionCode = 16
        versionName = "3.4"
        buildConfigField("String", "FOOTER_DEDICATION", javaString(razred.getProperty("posveta")))
        buildConfigField("String", "FOOTER_AUTHOR", javaString(razred.getProperty("autor")))
    }

    // Isti debug ključ na svakom računaru: nova verzija se instalira preko stare i napredak ostaje.
    // (Samo za probnu verziju; nije tajna. Za Google Play bi trebao poseban release ključ.)
    signingConfigs {
        getByName("debug") {
            storeFile = file("debug.keystore")
            storePassword = "android"
            keyAlias = "androiddebugkey"
            keyPassword = "android"
        }
        if (releaseKeys != null) {
            create("release") {
                storeFile = file(releaseKeys.getProperty("storeFile"))
                storePassword = releaseKeys.getProperty("storePassword")
                keyAlias = releaseKeys.getProperty("keyAlias")
                keyPassword = releaseKeys.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            if (releaseKeys != null) signingConfig = signingConfigs.getByName("release")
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

kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.JVM_17
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.datastore.preferences)
    debugImplementation(libs.androidx.compose.ui.tooling)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
}
