package ru.kode.pathfinder

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

interface Store {
  suspend fun saveConfiguration(configuration: Configuration)

  suspend fun replaceEnvironment(environment: Environment)

  suspend fun changeActiveEnvironment(id: EnvironmentId)
  fun activeEnvironmentId(): Flow<EnvironmentId?>
  suspend fun readActiveEnvironmentId(): EnvironmentId?

  fun environments(): Flow<List<Environment>>
  suspend fun readEnvironmentById(id: EnvironmentId): Environment?
  suspend fun readEnvironments(): List<Environment>

  fun urlConfigurations(environmentId: EnvironmentId): Flow<List<UrlConfiguration>>
  suspend fun readUrlConfiguration(urlSpecId: UrlSpecId, environmentId: EnvironmentId): UrlConfiguration?

  /**
   * Saves values of path variables of url configuration [id]. Delegates to [updatePathVariables] by default,
   * so stores written before it was added keep working.
   */
  suspend fun savePathVariables(id: UrlConfiguration.Id, pathVariableValues: Map<String, String>) {
    @Suppress("DEPRECATION")
    updatePathVariables(id, pathVariableValues)
  }

  /**
   * Saves values of query parameters of url configuration [id]. Delegates to [updateQueryParameters] by default,
   * so stores written before it was added keep working.
   */
  suspend fun saveQueryParameters(id: UrlConfiguration.Id, queryParameterValues: Map<String, String>) {
    @Suppress("DEPRECATION")
    updateQueryParameters(id, queryParameterValues)
  }

  @Deprecated(
    "Blocks the caller, and an asynchronous store (web) can't implement it",
    ReplaceWith("savePathVariables(id, pathVariableValues)"),
  )
  fun updatePathVariables(id: UrlConfiguration.Id, pathVariableValues: Map<String, String>): Unit =
    throw UnsupportedOperationException("${this::class.simpleName} implements savePathVariables only")

  @Deprecated(
    "Blocks the caller, and an asynchronous store (web) can't implement it",
    ReplaceWith("saveQueryParameters(id, queryParameterValues)"),
  )
  fun updateQueryParameters(id: UrlConfiguration.Id, queryParameterValues: Map<String, String>): Unit =
    throw UnsupportedOperationException("${this::class.simpleName} implements saveQueryParameters only")

  // Fallbacks. The defaults do not persist them: PathFinder keeps them in memory until the process dies.

  /**
   * Replaces all stored fallback configurations.
   */
  suspend fun saveFallbackConfigurations(configurations: List<EnvironmentFallbackConfiguration>) = Unit
  fun fallbackConfigurations(): Flow<List<EnvironmentFallbackConfiguration>> = flowOf(emptyList())

  /**
   * Remembers [baseUrl] as the last one which served a request for fallback [key].
   */
  suspend fun saveLastSuccessfulFallbackUrl(key: String, baseUrl: String) = Unit

  /**
   * The last successful base url by fallback key.
   */
  fun lastSuccessfulFallbackUrls(): Flow<Map<String, String>> = flowOf(emptyMap())
}
