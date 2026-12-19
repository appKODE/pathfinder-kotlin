# Changelog

## 0.15.1 - 2026-12-19
* Publishes `pathfinder-ui-common` and `pathfinder-ui-compose`, missing from 0.15.0. Use 0.15.1 instead of 0.15.0

## 0.15.0 - 2026-12-19
* Toolchain: Kotlin 2.4.21, Gradle 9.9.4, AGP 9.5.3, Compose Multiplatform 1.13.0, coroutines 1.11.0,
  `compileSdk` 37.1. `pathfinder-android-ui-compose` stays on androidx Compose 1.10.6 (the minimum, not a pin):
  Android-only apps choose their own Compose version.
  Apps compile against `compileSdk` 37.1 or newer
* `pathfinder-ui-compose` has no iosX64 target: Compose Multiplatform 1.13 does not publish it
* Every artifact is multiplatform with one target set: Android, JVM, iosArm64, iosSimulatorArm64, iosX64,
  macosArm64, js (browser), wasmJs (browser). `pathfinder-ui-compose` has no macOS target,
  `pathfinder-android-ui-compose` stays Android-only
* `pathfinder`: MD5 of the configuration checksum is common Kotlin instead of `MessageDigest`/CoreCrypto (same
  checksums). Store observation and listener calls run on `Dispatchers.Default` instead of `Dispatchers.IO`
  (there is no IO dispatcher on web): stores move their blocking work to IO themselves, as `SqlDelightStore` does
* `Store.savePathVariables` and `Store.saveQueryParameters` (suspend) replace the blocking `updatePathVariables` and
  `updateQueryParameters`, which are deprecated. The new methods delegate to the old ones by default, so custom
  stores keep working; `SqlDelightStore` implements only the new ones
* `pathfinder-store-sqldelight`: the schema is generated asynchronous to support the web worker driver. Drivers
  created by hand need `PathFinderDatabase.Schema.synchronous()` (`app.cash.sqldelight.async.coroutines`).
  New factories: `SqlDelightStore(url)` on JVM (SQLite JDBC, in memory by default) and
  `createSqlDelightStore(driver)` on web (sql.js worker, in memory). Saving path variables or query parameters
  writes in one transaction. iOS factory `SqlDelightStore()` also works on macOS
* New `pathfinder-ui-common`: state and actions of the configuration panel (`UrlListModel`, `ViewState`) and its
  texts and formatting (`Texts`), without Compose
* New `pathfinder-ui-compose`: the configuration panel on Compose Multiplatform (Android, iOS, JVM desktop, js,
  wasmJs), `PathFinder.createConfigurationPanelController()` in `ru.kode.pathfinder.ui.compose`
* `pathfinder-android-ui-compose` uses `pathfinder-ui-common` and no longer depends on amvi (and unicorn2).
  `UrlListViewModel`, `Intents`, `ViewState`, `BaseScreenUi` and the editor props leave its public API (the state
  and props are in `ru.kode.pathfinder.ui` now), its string resources are replaced by `Texts`

### Migration
* Drivers created by hand for `SqlDelightStore(driver)`: wrap them with `PathFinderDatabase.Schema.synchronous()`
  (`app.cash.sqldelight.async.coroutines`), the schema is asynchronous now
* Custom `Store` implementations: implement `savePathVariables` / `saveQueryParameters` (suspend) instead of the
  deprecated `updatePathVariables` / `updateQueryParameters`
* `pathfinder-android-ui-compose`: `UrlListViewModel`, `Intents` and `BaseScreenUi` are removed, `ViewState` and the
  editor props moved to `ru.kode.pathfinder.ui`; use the panel entry point instead of the removed classes
* Overridden `pathfinder-android-ui-compose` string resources (`strings.xml`) no longer apply: texts come from
  `Texts` in `pathfinder-ui-common`
* Stores are called on `Dispatchers.Default`: custom stores do their blocking work on IO themselves

## 0.14.2 - 2026-11-11
* `pathfinder-android-ui-compose` moves to amvi 0.10.0, which depends on `ru.kode:unicorn2` 2.3.0 instead of
  `ru.dimsuz:unicorn2-jvm` 2.2.0: apps on `ru.kode:unicorn2` failed `checkDuplicateClasses`

## 0.14.1 - 2026-11-11
* `pathfinder-store-sqldelight` and `pathfinder-android-ui-compose` lower Android `minSdk` from 26 to 23 (the AndroidX
  minimum): they use no API above 23, apps with `minSdk` 23-25 failed the manifest merge

## 0.14.0 - 2026-11-09
* Fallback base urls: `PathFinder.updateFallbackEnvironments(configurations)` stores ordered fallback base
  urls and a per-attempt timeout (`EnvironmentFallbackConfiguration`) under an app-chosen key (e.g. a country code),
  `DEFAULT_ENVIRONMENT_PARAMETERS_KEY` is used for a key without its own configuration.
  `updateFallbackKey(key)` selects the configuration, `readFallbackPlan(primaryBaseUrl, allowFallbacks)` returns
  the base urls to try for one request (`FallbackRequestPlan`), `markFallbackSuccess(key, baseUrl)` makes the
  base url which served a request go first in the next plans
* `SqlDelightStore` persists fallback configurations and last successful base urls. Store migration 3 adds the
  `FallbackConfiguration` and `LastSuccessfulFallback` tables, stored environments and overrides are kept
* `Store` has fallback methods with default implementations which do not persist: custom stores compile unchanged
* Add `PathFinder.currentEnvironmentFlow: StateFlow<Environment>`: the active environment and its changes
* Debug panel shows the fallback base urls (read-only)
* Debug panel: the url list could open empty or show a stale environment, because the environment and
  its urls were collected by separate flows racing each other

## 0.13.0 - 2026-11-08
* Kotlin Multiplatform: `pathfinder` and `pathfinder-store-sqldelight` target Android, JVM, iosArm64,
  iosSimulatorArm64, iosX64. Coordinates are unchanged, Gradle resolves the platform artifact.
  `pathfinder-android-ui-compose` stays Android-only
* `SqlDelightStore(driver: SqlDriver)` is public: pass any SQLDelight driver created with `PathFinderDatabase.Schema`
* iOS: `SqlDelightStore()` creates a store backed by `NativeSqliteDriver` (`pathfinder.db`)
* Configuration checksums are unchanged, stored environments and overrides survive the upgrade

### Breaking changes
* Android: `SqlDelightStore(context)` is a top-level function instead of a constructor.
  Kotlin sources compile unchanged, Java callers use `SqlDelightStoreFactoryKt.SqlDelightStore(context)`
* `pathfinder` is published as an Android AAR (`pathfinder-android`) / JVM jar (`pathfinder-jvm`) instead of one jar

## 0.12.0 - 2026-11-08
* `PathFinder.create` returns a ready instance: `buildUrl` works right after it returns
* `currentEnvironment` and listeners follow changes of the active environment (e.g. its `baseUrl`), not only switches
* Add `updateEnvironment(id, updater)` and `saveConfiguration(configuration)` to `PathFinder`
* Add `buildUrl(environmentId, id, …)` to build a url for an environment other than the active one
* Add named base urls: `Environment.additionalBaseUrls` and `UrlSpec.baseUrlKey`.
  The debug panel shows the host of a url which uses a named base url
* Fix: `SqlDelightStore.replaceEnvironment` changed the stored configuration version, so the next launch wiped all
  stored environments and overrides
* Fix: replacing with a new environment id created no urls for it, so `buildUrl` failed for that environment
* Fix: saving path variables or query parameters in the debug panel could fail with `no editedId in state`
* Publish to Maven Central via Central Portal; update dependencies (Kotlin 2.3.20, AGP 9.0.1, Compose 1.10.6,
  SQLDelight 2.4.1). Store migration 2 adds the new columns

### Breaking changes
* `switchEnvironment`, `replaceEnvironment`, `updateEachEnvironment` are `suspend` and finish the change before
  returning (they were fire-and-forget)
* `Store.changeActiveEnvironment` is `suspend`
* Listeners are no longer called once after `create`: there is nothing to wait for anymore.
  They are called on a switch or a change of the active environment
* `saveConfiguration` with a configuration which differs from the stored one still replaces all stored environments
  and overrides
* Installs where an earlier `replaceEnvironment` already changed the stored version get one reset of stored
  environments and overrides on the first launch with 0.12.0

### Migration
Dynamic base url (instead of calling `Store.replaceEnvironment` + `Store.changeActiveEnvironment`):

```kotlin
pathFinder.updateEnvironment(DYNAMIC_ENV_ID) { it.copy(baseUrl = "https://$host") }
pathFinder.switchEnvironment(DYNAMIC_ENV_ID)
```

Urls with another base url, either per call:

```kotlin
pathFinder.buildUrl(API_ENV_ID, urlSpecId)
```

or declared once:

```kotlin
Environment(
  id = EnvironmentId("prod"),
  name = "Production",
  baseUrl = "https://api.example.com/v2",
  additionalBaseUrls = mapOf("v1" to "https://api.example.com/v1"),
)
UrlSpec(pathTemplate = "config", httpMethod = UrlSpec.HttpMethod.GET, name = "Config", baseUrlKey = "v1")
```

## 0.11.1 - 2024-07-03
* Add "pathfinder_" prefix to all string resources. This should fix conflicts with common names like "action_cancel" which client application could also have.

## 0.11.0 - 2024-06-05
* Update dependencies

## 0.10.0 - 2023-12-11
* Add the ability to replace/update environment properties dynamically

```kotlin
private fun changeBaseUrl(pathFinder: PathFinder, baseUrl: String) {
  pathFinder.updateEachEnvironment { env ->
    env.copy(baseUrl = baseUrl)
  }
}
```

```kotlin
private fun replace(pathFinder: PathFinder) {
  // replace single environment properties with a new set
  pathFinder.replaceEnvironment(myNewEnvironment)
}
```


