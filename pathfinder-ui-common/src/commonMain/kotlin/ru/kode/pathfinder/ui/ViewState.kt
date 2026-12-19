package ru.kode.pathfinder.ui

import ru.kode.pathfinder.Environment
import ru.kode.pathfinder.EnvironmentFallbackConfiguration
import ru.kode.pathfinder.UrlConfiguration

data class ViewState(val content: Content? = null) {
  data class Content(
    val activeEnvironment: Environment,
    val urls: List<UrlConfiguration>,
    val fallbacks: List<EnvironmentFallbackConfiguration> = emptyList(),
    val editedId: UrlConfiguration.Id? = null,
    val showActiveEnvSelector: List<Environment>? = null,
    val showPathVariableEditor: PathVariableEditorProps? = null,
    val showQueryParameterEditor: QueryParameterEditorProps? = null,
  )
}

data class PathVariableEditorProps(val variables: List<Variable>) {
  data class Variable(val name: String, val value: String)
}

data class QueryParameterEditorProps(val parameters: List<Parameter>) {
  data class Parameter(val name: String, val value: String)
}
