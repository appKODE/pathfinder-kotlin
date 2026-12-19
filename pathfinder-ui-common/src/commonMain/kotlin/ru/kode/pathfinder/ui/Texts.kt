package ru.kode.pathfinder.ui

import ru.kode.pathfinder.EnvironmentFallbackConfiguration
import ru.kode.pathfinder.UrlConfiguration

/**
 * Texts of the configuration panel, shared by the Compose UIs.
 */
object Texts {
  const val ACTIVE_ENVIRONMENT = "Active Environment"
  const val CHANGE = "Change"
  const val FALLBACKS = "Fallback base urls"
  const val SELECT_ENVIRONMENT_TITLE = "Change environment"
  const val PATH_VARIABLES = "Path variables:"
  const val QUERY_PARAMETERS = "Query parameters:"
  const val NO_VALUES = "Not defined"
  const val EDIT = "Edit"
  const val SAVE = "Save"
  const val CANCEL = "Cancel"
  const val EDIT_PATH_VARIABLES_TITLE = "Edit variables"
  const val EDIT_QUERY_PARAMETERS_TITLE = "Edit parameters"

  fun fallbackTitle(fallback: EnvironmentFallbackConfiguration) =
    "${fallback.key}, timeout ${fallback.requestTimeout} ms"

  fun fallbackBaseUrls(fallback: EnvironmentFallbackConfiguration) = fallback.baseUrls.joinToString("\n")

  /**
   * Host of the url's own base url, or null when it uses the environment's one.
   */
  fun host(url: UrlConfiguration, additionalBaseUrls: Map<String, String>): String? = url.baseUrlKey
    ?.let { additionalBaseUrls[it] ?: it }
    ?.substringAfter("://")
    ?.substringBefore('/')

  /**
   * `name=value` pairs of the non-empty values, or [NO_VALUES].
   */
  fun values(values: Map<String, String>): String = values.filterValues { it.isNotEmpty() }
    .entries.joinToString { (key, value) -> "$key=$value" }
    .ifEmpty { NO_VALUES }
}
