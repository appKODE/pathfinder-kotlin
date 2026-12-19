import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl

plugins {
  alias(libs.plugins.kotlinMultiplatform)
  alias(libs.plugins.androidKmpLibrary)
  alias(libs.plugins.sqlDelight)
  alias(libs.plugins.vanniktech.maven.publish)
  alias(libs.plugins.kover)
}

group = providers.gradleProperty("pomGroupId").get()
version = providers.gradleProperty("versionName").get()

kotlin {
  jvmToolchain(17)

  jvm {
    compilerOptions {
      moduleName.set("pathfinder-store-sqldelight")
    }
  }

  androidLibrary {
    namespace = "ru.kode.pathfinder.android.store"
    compileSdk {
      version = release(libs.versions.compileSdk.get().toInt()) { minorApiLevel = libs.versions.compileSdkMinor.get().toInt() }
    }
    minSdk = 23
  }

  iosArm64()
  iosSimulatorArm64()
  iosX64()
  macosArm64()

  js {
    browser {
      testTask { useKarma { useChromeHeadless() } }
    }
  }

  @OptIn(ExperimentalWasmDsl::class)
  wasmJs {
    browser {
      testTask { useKarma { useChromeHeadless() } }
    }
  }

  sourceSets {
    commonMain.dependencies {
      api(project(":pathfinder"))
      // was exposed by the SQLDelight 2.0 plugin in 0.11.x, consumers rely on it
      api(libs.sqlDelightRuntime)
      implementation(libs.sqlDelightCoroutines)
    }
    androidMain.dependencies {
      implementation(libs.sqlDelightAndroidDriver)
    }
    appleMain.dependencies {
      implementation(libs.sqlDelightNativeDriver)
    }
    jvmMain.dependencies {
      implementation(libs.sqlDelightJvmDriver)
    }
    webMain.dependencies {
      implementation(libs.sqlDelightWebWorkerDriver)
    }
    commonTest.dependencies {
      implementation(kotlin("test"))
      implementation(libs.coroutines.test)
    }
    jvmTest.dependencies {
      implementation(kotlin("test-junit5"))
    }
    webTest.dependencies {
      implementation(npm("@cashapp/sqldelight-sqljs-worker", libs.versions.sqlDelight.get()))
      implementation(npm("sql.js", "1.12.0"))
    }
    wasmJsTest.dependencies {
      // org.w3c.dom.Worker of Kotlin/Wasm
      implementation(libs.kotlinxBrowser)
    }
  }
}

sqldelight {
  databases {
    create("PathFinderDatabase") {
      packageName.set("ru.kode.pathfinder.android.store")
      // the web driver is asynchronous only; sync drivers take the schema via synchronous()
      generateAsync.set(true)
      schemaOutputDirectory.set(file("src/commonMain/sqldelight/databases"))
    }
  }
}

mavenPublishing {
  coordinates(artifactId = "pathfinder-store-sqldelight")

  publishToMavenCentral()
  signAllPublications()

  pom {
    val pomName: String by project
    val pomDescription: String by project
    val pomUrl: String by project
    val pomScmUrl: String by project
    val pomScmConnection: String by project
    val pomScmDevConnection: String by project
    val pomLicenseName: String by project
    val pomLicenseUrl: String by project
    val pomLicenseDist: String by project
    val pomDeveloperId: String by project
    val pomDeveloperName: String by project

    name.set(pomName)
    description.set(pomDescription)
    url.set(pomUrl)

    scm {
      url.set(pomScmUrl)
      connection.set(pomScmConnection)
      developerConnection.set(pomScmDevConnection)
    }

    licenses {
      license {
        name.set(pomLicenseName)
        url.set(pomLicenseUrl)
        distribution.set(pomLicenseDist)
      }
    }

    developers {
      developer {
        id.set(pomDeveloperId)
        name.set(pomDeveloperName)
      }
    }
  }
}
