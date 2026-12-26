import org.jetbrains.compose.desktop.application.dsl.TargetFormat
import org.jetbrains.compose.reload.gradle.AbstractComposeHotRun
import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl
import org.jetbrains.kotlin.gradle.plugin.KotlinPlatformType

plugins {
  alias(libs.plugins.kotlinMultiplatform)
  alias(libs.plugins.composeMultiplatform)
  alias(libs.plugins.composeCompiler)
  alias(libs.plugins.androidApplication)
  alias(libs.plugins.kotlinSerialization)
}

kotlin {
  androidTarget()

  jvm("desktop")

  @OptIn(ExperimentalWasmDsl::class)
  wasmJs {
    browser {
      commonWebpackConfig {
        outputFileName = "bunnypedia.js"
      }
    }
    binaries.executable()
  }

  listOf(
      iosArm64(),
      iosSimulatorArm64(),
    )
    .forEach { target ->
      target.binaries.framework {
        baseName = "ComposeApp"
        isStatic = true
      }
    }

  sourceSets {
    val desktopMain by getting

    commonMain.dependencies {
      implementation(project(":shared"))
      @Suppress("DEPRECATION") implementation(compose.runtime)
      @Suppress("DEPRECATION") implementation(compose.foundation)
      @Suppress("DEPRECATION") implementation(compose.material3)
      @Suppress("DEPRECATION") implementation(compose.ui)
      @Suppress("DEPRECATION") implementation(compose.components.resources)
      implementation(libs.kotlinx.serialization.json)
      implementation(libs.kotlinx.coroutines.core)
      implementation(libs.lifecycle.viewmodel.compose)
      implementation(libs.navigation.compose)
      implementation(libs.compose.ui.backhandler)
      implementation(libs.multiplatform.settings.no.arg)
    }

    androidMain.dependencies {
      implementation(libs.kotlinx.coroutines.android)
      implementation(libs.androidx.activity.compose)
    }

    desktopMain.dependencies {
      implementation(compose.desktop.currentOs)
      implementation(libs.kotlinx.coroutines.swing)
    }

    val desktopTest by getting {
      dependencies { implementation(kotlin("test")) }
    }

    iosMain.dependencies {}

    wasmJsMain.dependencies {}
  }
}

val catalogSources = rootProject.layout.projectDirectory.dir("database")
val catalogSeed = catalogSources.file("dbseed.py")
val catalogResources = layout.buildDirectory.dir("generated/catalogResources")
val catalogFile = layout.buildDirectory.file("generated/cardCatalog/cards.sqlite3")
val generateCardCatalog by
  tasks.registering(Exec::class) {
    inputs.file(catalogSeed).withPathSensitivity(PathSensitivity.RELATIVE)
    inputs
      .files(fileTree(catalogSources) { include("*.json") })
      .withPathSensitivity(PathSensitivity.RELATIVE)
    outputs.file(catalogFile)
    commandLine("python3", catalogSeed.asFile, "--output", catalogFile.get().asFile)
  }

val stageCatalogResources by
  tasks.registering(Sync::class) {
    from(layout.projectDirectory.dir("src/commonMain/composeResources"))
    from(generateCardCatalog) { into("files") }
    into(catalogResources)
  }

compose.resources {
  packageOfResClass = "com.fueledbycaffeine.bunnypedia.resources"
  customDirectory(
    sourceSetName = "commonMain",
    directoryProvider = stageCatalogResources.map { catalogResources.get() },
  )
}

android {
  namespace = "com.fueledbycaffeine.bunnypedia.kmp"
  compileSdk { version = release(37) { minorApiLevel = 2 } }

  defaultConfig {
    applicationId = "com.fueledbycaffeine.bunnypedia.kmp"
    minSdk = 24
    targetSdk = 37
    versionCode = 1
    versionName = "1.0"
  }

  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
  }
}

compose.desktop {
  application {
    mainClass = "com.fueledbycaffeine.bunnypedia.MainKt"
    nativeDistributions {
      targetFormats(TargetFormat.Dmg, TargetFormat.Msi, TargetFormat.Deb)
      packageName = "Bunnypedia"
      packageVersion = "1.0.0"
    }
  }
}

// Configure hot reload to use JBR 25 for full DCEVM support
tasks.withType<AbstractComposeHotRun>().configureEach {
  javaLauncher.set(
    javaToolchains.launcherFor {
      languageVersion.set(JavaLanguageVersion.of(25))
      vendor.set(JvmVendorSpec.JETBRAINS)
    }
  )
}

composeCompiler {
  targetKotlinPlatforms.set(
    KotlinPlatformType.values().filterNot { it == KotlinPlatformType.native }.asIterable()
  )
}
