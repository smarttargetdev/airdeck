import com.google.gms.googleservices.GoogleServicesPlugin.MissingGoogleServicesStrategy

plugins {
  alias(libs.plugins.android.application)
  alias(libs.plugins.kotlin.compose)
  alias(libs.plugins.google.devtools.ksp)
  alias(libs.plugins.secrets)
  alias(libs.plugins.google.services)
}

android {
  namespace = "br.com.smarttarget.android.airdeck"
  compileSdk { version = release(36) { minorApiLevel = 1 } }

  val versionPropsText =
      providers
          .fileContents(rootProject.layout.projectDirectory.file("version.properties"))
          .asText
          .orElse("RELEASE=1\nREVISION=0\nBUILD=1")
          .get()
  val versionPropsMap =
      versionPropsText
          .lineSequence()
          .map { it.trim() }
          .filter { it.isNotEmpty() && !it.startsWith("#") && it.contains("=") }
          .associate { it.substringBefore("=").trim() to it.substringAfter("=").trim() }
  val currentRelease = versionPropsMap["RELEASE"]?.toIntOrNull() ?: 1
  val currentRevision = versionPropsMap["REVISION"]?.toIntOrNull() ?: 0
  val currentBuildNumber =
      (versionPropsMap["BUILD"] ?: versionPropsMap["BUILD_NUMBER"])?.toIntOrNull() ?: 1
  val currentVersionName = "$currentRelease.$currentRevision.$currentBuildNumber"

  defaultConfig {
    applicationId = "br.com.smarttarget.android.airdeck"
    minSdk = 24
    targetSdk = 36
    versionCode = currentBuildNumber
    versionName = currentVersionName

    testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
  }

  // Do not remove or modify these signingConfigs. They are necessary for building, installing,
  // and updating Android apps in AI Studio.
  signingConfigs {
    create("release") {
      val keystorePath = System.getenv("KEYSTORE_PATH") ?: "${rootDir}/my-upload-key.jks"
      storeFile = file(keystorePath)
      storePassword = System.getenv("STORE_PASSWORD")
      keyAlias = "upload"
      keyPassword = System.getenv("KEY_PASSWORD")
    }
    create("debugConfig") {
      storeFile = file("${rootDir}/debug.keystore")
      storePassword = "android"
      keyAlias = "androiddebugkey"
      keyPassword = "android"
    }
  }

  buildTypes {
    release {
      isCrunchPngs = false
      isMinifyEnabled = false
      proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
      // Do not remove or modify this signingConfig assignment. It is necessary for Android apps in
      // AI Studio.
      signingConfig = signingConfigs.getByName("release")
    }
    debug {
      // Do not remove or modify this signingConfig assignment. It is necessary for Android apps in
      // AI Studio.
      signingConfig = signingConfigs.getByName("debugConfig")
    }
  }
  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_11
    targetCompatibility = JavaVersion.VERSION_11
  }
  buildFeatures {
    compose = true
    buildConfig = true
  }
  testOptions { unitTests { isIncludeAndroidResources = true } }
  dependenciesInfo {
    includeInApk = false
    includeInBundle = true
  }
}

// Configure the Secrets Gradle Plugin to use .env and .env.example files
// to match the convention used in Web projects.
secrets {
  propertiesFileName = ".env"
  defaultPropertiesFileName = ".env.example"
  ignoreList.add("FIREBASE_APPCHECK_DEBUG_TOKEN")
}

googleServices { missingGoogleServicesStrategy = MissingGoogleServicesStrategy.WARN }

// Some unused dependencies are commented out below instead of being removed.
// This makes it easy to add them back in the future if needed.
dependencies {
  implementation(platform(libs.androidx.compose.bom))
  implementation(platform(libs.firebase.bom))
  // implementation(libs.accompanist.permissions)
  implementation(libs.androidx.activity.compose)
  // implementation(libs.androidx.camera.camera2)
  // implementation(libs.androidx.camera.core)
  // implementation(libs.androidx.camera.lifecycle)
  // implementation(libs.androidx.camera.view)
  implementation(libs.androidx.compose.material.icons.core)
  implementation(libs.androidx.compose.material.icons.extended)
  implementation(libs.compose.icons.font.awesome)
  implementation(libs.androidx.compose.material3)
  implementation(libs.androidx.compose.ui)
  implementation(libs.androidx.compose.ui.graphics)
  implementation(libs.androidx.compose.ui.tooling.preview)
  implementation(libs.androidx.core.ktx)
  implementation(libs.androidx.datastore.preferences)
  implementation(libs.androidx.lifecycle.runtime.compose)
  implementation(libs.androidx.lifecycle.runtime.ktx)
  implementation(libs.androidx.lifecycle.viewmodel.compose)
  // implementation(libs.androidx.navigation.compose)
  // implementation(libs.androidx.room.ktx)
  // implementation(libs.androidx.room.runtime)
  implementation(libs.coil.compose)
  implementation(libs.coil.svg)
  // implementation(libs.converter.moshi)
  // implementation(libs.firebase.ai)
  // Uncomment to use Firestore:
  // implementation(libs.firebase.firestore)

  // Uncomment ALL FOUR of the following dependencies together to use Firebase Auth and Google
  // Sign-In via Credential Manager:
  // implementation(libs.firebase.auth)
  // implementation(libs.androidx.credentials)
  // implementation(libs.androidx.credentials.play.services)
  // implementation(libs.googleid)
  // implementation(libs.firebase.appcheck.recaptcha)
  // implementation(libs.firebase.appcheck.debug)
  implementation(libs.kotlinx.coroutines.android)
  implementation(libs.kotlinx.coroutines.core)
  // implementation(libs.logging.interceptor)
  // implementation(libs.moshi.kotlin)
  // implementation(libs.okhttp)
  // implementation(libs.play.services.location)
  // implementation(libs.retrofit)
  testImplementation(libs.androidx.compose.ui.test.junit4)
  testImplementation(libs.androidx.core)
  testImplementation(libs.androidx.junit)
  testImplementation(libs.junit)
  testImplementation(libs.kotlinx.coroutines.test)
  testImplementation(libs.robolectric)
  androidTestImplementation(platform(libs.androidx.compose.bom))
  androidTestImplementation(libs.androidx.compose.ui.test.junit4)
  androidTestImplementation(libs.androidx.espresso.core)
  androidTestImplementation(libs.androidx.junit)
  androidTestImplementation(libs.androidx.runner)
  debugImplementation(libs.androidx.compose.ui.test.manifest)
  debugImplementation(libs.androidx.compose.ui.tooling)
  // "ksp"(libs.androidx.room.compiler)
  // "ksp"(libs.moshi.kotlin.codegen)
}

abstract class IncrementBuildNumberTask : DefaultTask() {
  @get:Input abstract val releaseNumber: Property<Int>
  @get:Input abstract val revisionNumber: Property<Int>
  @get:Input abstract val nextBuildNumber: Property<Int>
  @get:Internal abstract val versionFile: RegularFileProperty
  @get:Internal abstract val manifestFile: RegularFileProperty

  @TaskAction
  fun run() {
    val release = releaseNumber.get()
    val revision = revisionNumber.get()
    val nextBuild = nextBuildNumber.get()
    val nextVersionName = "$release.$revision.$nextBuild"

    versionFile.get().asFile.writeText(
        "RELEASE=$release\nREVISION=$revision\nBUILD=$nextBuild\n"
    )

    val manifest = manifestFile.get().asFile
    if (manifest.exists()) {
      val content = manifest.readText()
      var updated = content
      val versionCodeRegex = Regex("""android:versionCode="[^"]*"""")
      val versionNameRegex = Regex("""android:versionName="[^"]*"""")
      updated =
          if (versionCodeRegex.containsMatchIn(updated)) {
            versionCodeRegex.replace(updated, """android:versionCode="$nextBuild"""")
          } else {
            updated.replaceFirst(
                """xmlns:tools="http://schemas.android.com/tools"""",
                """xmlns:tools="http://schemas.android.com/tools"\n    android:versionCode="$nextBuild""""
            )
          }
      updated =
          if (versionNameRegex.containsMatchIn(updated)) {
            versionNameRegex.replace(updated, """android:versionName="$nextVersionName"""")
          } else {
            updated.replaceFirst(
                """android:versionCode="$nextBuild"""",
                """android:versionCode="$nextBuild"\n    android:versionName="$nextVersionName""""
            )
          }
      if (updated != content) {
        manifest.writeText(updated)
      }
    }
  }
}

run {
  val distVersionName = android.defaultConfig.versionName ?: "1.0.1"
  val currentBuildNumber = android.defaultConfig.versionCode ?: 1
  val versionPropsText =
      providers
          .fileContents(rootProject.layout.projectDirectory.file("version.properties"))
          .asText
          .orElse("RELEASE=1\nREVISION=0\nBUILD=1")
          .get()
  val versionPropsMap =
      versionPropsText
          .lineSequence()
          .map { it.trim() }
          .filter { it.isNotEmpty() && !it.startsWith("#") && it.contains("=") }
          .associate { it.substringBefore("=").trim() to it.substringAfter("=").trim() }
  val currentRelease = versionPropsMap["RELEASE"]?.toIntOrNull() ?: 1
  val currentRevision = versionPropsMap["REVISION"]?.toIntOrNull() ?: 0

  val distributionDir = rootProject.layout.projectDirectory.dir("distribution")
  val versionPropsFile = rootProject.layout.projectDirectory.file("version.properties")
  val androidManifestFile = layout.projectDirectory.file("src/main/AndroidManifest.xml")

  val incrementBuildNumber =
      tasks.register<IncrementBuildNumberTask>("incrementBuildNumber") {
        releaseNumber.set(currentRelease)
        revisionNumber.set(currentRevision)
        nextBuildNumber.set(currentBuildNumber + 1)
        versionFile.set(versionPropsFile)
        manifestFile.set(androidManifestFile)
        outputs.upToDateWhen { false }
      }

  val copyDebugDistributionApk =
      tasks.register<Copy>("copyDebugDistributionApk") {
        from(layout.buildDirectory.dir("outputs/apk/debug")) {
          include("*.apk")
          rename(".*\\.apk", "air-deck-v$distVersionName-debug.apk")
        }
        into(distributionDir)
      }

  val copyReleaseDistributionApk =
      tasks.register<Copy>("copyReleaseDistributionApk") {
        from(layout.buildDirectory.dir("outputs/apk/release")) {
          include("*.apk")
          rename(".*\\.apk", "air-deck-v$distVersionName-release.apk")
        }
        into(distributionDir)
      }

  tasks.configureEach {
    if (name == "assembleDebug") {
      finalizedBy(copyDebugDistributionApk, incrementBuildNumber)
    } else if (name == "assembleRelease") {
      finalizedBy(copyReleaseDistributionApk, incrementBuildNumber)
    }
  }
}
