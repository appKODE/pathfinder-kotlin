pluginManagement {
  repositories {
    gradlePluginPortal()
    google()
    mavenCentral()
  }
}

dependencyResolutionManagement {
  // the Kotlin JS/Wasm plugin adds the Node.js, Yarn and Binaryen repositories to the projects: they are declared
  // below and the project ones are ignored
  repositoriesMode.set(RepositoriesMode.PREFER_SETTINGS)
  repositories {
    google()
    mavenCentral()
    ivyDistribution("https://nodejs.org/dist", "v[revision]/[artifact](-v[revision]-[classifier]).[ext]", "org.nodejs")
    ivyDistribution(
      "https://github.com/yarnpkg/yarn/releases/download",
      "v[revision]/[artifact](-v[revision]).[ext]",
      "com.yarnpkg",
    )
    ivyDistribution(
      "https://github.com/WebAssembly/binaryen/releases/download",
      "version_[revision]/[artifact]-version_[revision]-[classifier].[ext]",
      "com.github.webassembly",
    )
  }
}

rootProject.name = "pathfinder-kotlin"

include("pathfinder")
include("pathfinder-android-ui-compose")
include("pathfinder-android-sample")
include("pathfinder-store-sqldelight")
include("pathfinder-test-fixtures")
include("pathfinder-ui-common")
include("pathfinder-ui-compose")

fun RepositoryHandler.ivyDistribution(url: String, pattern: String, group: String) = exclusiveContent {
  forRepository {
    ivy(url) {
      patternLayout { artifact(pattern) }
      metadataSources { artifact() }
    }
  }
  filter { includeGroup(group) }
}
