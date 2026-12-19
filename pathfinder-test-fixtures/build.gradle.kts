import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl

// test doubles shared by the tests of every module, not published
plugins {
  alias(libs.plugins.kotlinMultiplatform)
  alias(libs.plugins.androidKmpLibrary)
}

kotlin {
  jvmToolchain(17)

  jvm()

  androidLibrary {
    namespace = "ru.kode.pathfinder.test"
    compileSdk {
      version = release(libs.versions.compileSdk.get().toInt()) { minorApiLevel = libs.versions.compileSdkMinor.get().toInt() }
    }
    minSdk = 21
  }

  iosArm64()
  iosSimulatorArm64()
  iosX64()
  macosArm64()
  js { browser() }

  @OptIn(ExperimentalWasmDsl::class)
  wasmJs { browser() }

  sourceSets {
    commonMain.dependencies {
      implementation(project(":pathfinder"))
    }
  }
}
