plugins {
  alias(libs.plugins.android.application)
  alias(libs.plugins.kotlin.compose)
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

    // 1. Obtiene la ruta desde tu variable de entorno (ej. C:\Users\eduar\secrets.json)
    val secretsPath = System.getenv("CREDENCIALES") ?: ""
    val secretsFile = file(secretsPath)

    // 2. Lee el contenido JSON del archivo si existe; si no, usa "{}"
    val rawJson = if (secretsPath.isNotEmpty() && secretsFile.exists()) {
      secretsFile.readText(Charsets.UTF_8)
    } else {
      "{}"
    }

    // 3. Limpia saltos de línea y escapa comillas para evitar errores en BuildConfig.java
    val escapedJson = rawJson
      .replace("\r", "")
      .replace("\n", "")
      .replace("\"", "\\\"")

    buildConfigField("String", "SECRETS", "\"$escapedJson\"")
  }

  buildFeatures {
    buildConfig = true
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
  }
  buildToolsVersion = "36.0.0"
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