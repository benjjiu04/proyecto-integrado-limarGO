plugins {
  alias(libs.plugins.android.application)
  alias(libs.plugins.kotlin.compose)
  alias(libs.plugins.kotlin.serialization)
}

android {
  namespace = "benjaminv_isabel.app.proyectolimargo"
  compileSdk {
    version = release(37)
  }

  defaultConfig {
    applicationId = "benjaminv_isabel.app.proyectolimargo"
    minSdk = 24
    targetSdk = 37
    versionCode = 1
    versionName = "1.0"

    testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

    // Lee la ruta de secretos.json desde la variable de entorno CREDENCIALES.
    // Lee la ruta de secretos.json desde la variable de entorno CREDENCIALES.
    val secretsPath = System.getenv("CREDENCIALES") ?: "${System.getProperty("user.home")}/secretos.json"

    // Solo crea el File si hay ruta; si no, usa "{}" y el sync no falla.
    val rawJson = if (secretsPath.isNotEmpty() && file(secretsPath).exists()) {
      file(secretsPath).readText(Charsets.UTF_8)
    } else {
      "{}"
    }

    // Limpia saltos de línea y escapa comillas para BuildConfig.
    val escapedJson = rawJson
      .replace("\r", "")
      .replace("\n", "")
      .replace("\"", "\\\"")

    buildConfigField("String", "SECRETS", "\"$escapedJson\"")
  }

  buildTypes {
    release {
      optimization {
        enable = false
      }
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

dependencies {
  implementation(libs.kotlinx.datetime)
  implementation(platform(libs.androidx.compose.bom))
  implementation(libs.androidx.activity.compose)
  implementation(libs.androidx.compose.material3)
  implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.11.0")
  implementation(libs.androidx.compose.ui)
  api("com.squareup.okhttp3:okhttp:5.5.1")
  api("org.jetbrains.kotlinx:kotlinx-serialization-json:1.13.0")
  implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.11.0")
  implementation(libs.androidx.compose.ui.graphics)
  implementation(libs.androidx.compose.ui.tooling.preview)
  implementation(libs.androidx.core.ktx)
  implementation(libs.androidx.lifecycle.runtime.ktx)
  testImplementation(libs.junit)
  androidTestImplementation(platform(libs.androidx.compose.bom))
  androidTestImplementation(libs.androidx.compose.ui.test.junit4)
  androidTestImplementation(libs.androidx.espresso.core)
  androidTestImplementation(libs.androidx.junit)
  debugImplementation(libs.androidx.compose.ui.test.manifest)
  debugImplementation(libs.androidx.compose.ui.tooling)
}