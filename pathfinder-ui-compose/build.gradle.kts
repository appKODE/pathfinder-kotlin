import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl

plugins {
  alias(libs.plugins.kotlinMultiplatform)
  alias(libs.plugins.androidKmpLibrary)
  alias(libs.plugins.composeMultiplatform)
  alias(libs.plugins.kotlinCompose)
  alias(libs.plugins.vanniktech.maven.publish)
}

group = providers.gradleProperty("pomGroupId").get()
version = providers.gradleProperty("versionName").get()

kotlin {
  jvmToolchain(17)

  jvm {
    compilerOptions {
      moduleName.set("pathfinder-ui-compose")
    }
  }

  androidLibrary {
    namespace = "ru.kode.pathfinder.ui.compose"
    compileSdk {
      version = release(libs.versions.compileSdk.get().toInt()) { minorApiLevel = libs.versions.compileSdkMinor.get().toInt() }
    }
    minSdk = 23
  }

  iosArm64()
  iosSimulatorArm64()

  js {
    // Compose UI tests need a webpack bundle with the Skiko runtime (CMP-4906)
    binaries.executable()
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

  compilerOptions {
    optIn.add("androidx.compose.material.ExperimentalMaterialApi")
  }

  sourceSets {
    commonMain.dependencies {
      api(project(":pathfinder"))
      implementation(project(":pathfinder-ui-common"))
      implementation(libs.cmpRuntime)
      implementation(libs.cmpFoundation)
      implementation(libs.cmpMaterial)
    }
    commonTest.dependencies {
      implementation(kotlin("test"))
      implementation(libs.cmpUiTest)
      implementation(project(":pathfinder-test-fixtures"))
    }
    jvmTest.dependencies {
      implementation(compose.desktop.currentOs)
    }
  }
}

mavenPublishing {
  coordinates(artifactId = "pathfinder-ui-compose")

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
