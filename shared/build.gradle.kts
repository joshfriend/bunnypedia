plugins {
  alias(libs.plugins.kotlinMultiplatform)
}

kotlin {
  jvm()

  wasmJs {
    browser()
  }

  listOf(
      iosArm64(),
      iosSimulatorArm64(),
    )
    .forEach { target ->
      target.binaries.framework {
        baseName = "Shared"
        isStatic = true
      }
    }

  applyDefaultHierarchyTemplate()

  sourceSets {
    commonMain.dependencies {
      implementation(libs.kotlinx.coroutines.core)
    }

    val localMain by creating {
      dependsOn(commonMain.get())
      dependencies {
        implementation(libs.androidx.sqlite.bundled)
        implementation(libs.okio)
      }
    }
    jvmMain.get().dependsOn(localMain)
    iosMain.get().dependsOn(localMain)

    wasmJsMain.dependencies {
      npm("sql.js", libs.versions.sqljs.get())
    }
  }
}
