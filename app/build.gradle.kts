import java.util.Properties

plugins {
  alias(libs.plugins.android.application)
  alias(libs.plugins.compose.compiler)
  alias(libs.plugins.kotlin.serialization)
  alias(libs.plugins.google.services)
}

val keystorePropsFile = rootProject.file("keystore.properties")
val keystoreProps = Properties().apply {
  if (keystorePropsFile.exists()) {
    keystorePropsFile.inputStream().use { load(it) }
  }
}

android {
  namespace = "com.shopwin.ecommerce"
  compileSdk = 36

  defaultConfig {
    applicationId = "com.shopwin.ecommerce"
    minSdk = 24
    targetSdk = 35
    versionCode = 1
    versionName = "1.0.0"

    // URL raw de GitHub para actualizaciones diarias cada 24h (actualiza con tu usuario/repo tras subirlo)
    buildConfigField(
      "String",
      "GITHUB_PRODUCTS_URL",
      "\"https://raw.githubusercontent.com/jijascuas/shopwin-ecommerce/main/data/daily_products.json\""
    )
    // URL publica de la Politica de Privacidad (GitHub Pages desde /docs/privacy-policy.html)
    buildConfigField(
      "String",
      "PRIVACY_POLICY_URL",
      "\"https://jijascuas.github.io/shopwin-ecommerce/privacy-policy.html\""
    )
    // IDs oficiales de prueba de Google AdMob (reemplazar por tus IDs de produccion en AdMob antes de publicar)
    buildConfigField(
      "String",
      "ADMOB_BANNER_ID",
      "\"ca-app-pub-3940256099942544/6300978111\""
    )
    buildConfigField(
      "String",
      "ADMOB_INTERSTITIAL_ID",
      "\"ca-app-pub-3940256099942544/1033173712\""
    )
    buildConfigField(
      "String",
      "ADMOB_REWARDED_ID",
      "\"ca-app-pub-3940256099942544/5224354917\""
    )
  }

  signingConfigs {
    create("release") {
      if (keystorePropsFile.exists()) {
        storeFile = rootProject.file(keystoreProps.getProperty("storeFile"))
        storePassword = keystoreProps.getProperty("storePassword")
        keyAlias = keystoreProps.getProperty("keyAlias")
        keyPassword = keystoreProps.getProperty("keyPassword")
      }
    }
  }

  buildTypes {
    release {
      isMinifyEnabled = false
      if (keystorePropsFile.exists()) {
        signingConfig = signingConfigs.getByName("release")
      }
      proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
    }
  }

  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
  }

  buildFeatures {
    compose = true
    buildConfig = true
    aidl = false
    shaders = false
  }

  packaging {
    resources {
      excludes += "/META-INF/{AL2.0,LGPL2.1}"
    }
  }
}

kotlin {
  jvmToolchain(17)
}

dependencies {
  val composeBom = platform(libs.androidx.compose.bom)
  implementation(composeBom)
  androidTestImplementation(composeBom)

  // Core Android
  implementation(libs.androidx.core.ktx)
  implementation(libs.androidx.lifecycle.runtime.ktx)
  implementation(libs.androidx.activity.compose)
  implementation(libs.androidx.lifecycle.runtime.compose)
  implementation(libs.androidx.lifecycle.viewmodel.compose)

  // Compose & Material 3
  implementation(libs.androidx.compose.ui)
  implementation(libs.androidx.compose.ui.tooling.preview)
  implementation(libs.androidx.compose.material3)
  implementation(libs.androidx.compose.material.icons.extended)
  debugImplementation(libs.androidx.compose.ui.tooling)
  debugImplementation(libs.androidx.compose.ui.test.manifest)

  // Networking, Images & Local Persistence
  implementation(libs.okhttp)
  implementation(libs.coil.compose)
  implementation(libs.androidx.browser)
  implementation(libs.kotlinx.serialization.json)
  implementation(libs.kotlinx.coroutines.android)
  implementation(libs.kotlinx.coroutines.play.services)
  implementation(libs.androidx.datastore.preferences)

  // Firebase (Anonymous Auth + Firestore + Analytics)
  implementation(platform(libs.firebase.bom))
  implementation(libs.firebase.auth)
  implementation(libs.firebase.firestore)
  implementation(libs.firebase.analytics)

  // Google AdMob
  implementation(libs.play.services.ads)

  // Testing
  testImplementation(libs.junit)
  testImplementation(libs.kotlinx.coroutines.test)
  androidTestImplementation(libs.androidx.compose.ui.test.junit4)
  androidTestImplementation(libs.androidx.test.core)
  androidTestImplementation(libs.androidx.test.ext.junit)
  androidTestImplementation(libs.androidx.test.runner)
  androidTestImplementation(libs.androidx.test.espresso.core)
}
