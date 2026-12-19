package ru.kode.pathfinder.ui

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ru.kode.pathfinder.EnvironmentId
import ru.kode.pathfinder.Store
import ru.kode.pathfinder.UrlConfiguration

/**
 * State and actions of the url list screen, shared by the Compose UIs. Lives as long as [scope]: pass the scope of
 * the composition (`rememberCoroutineScope()`).
 */
@OptIn(ExperimentalCoroutinesApi::class)
class UrlListModel(private val store: Store, private val scope: CoroutineScope) {
  private val _state = MutableStateFlow(ViewState())
  val state: StateFlow<ViewState> = _state.asStateFlow()

  init {
    // one flow, so the active environment and its urls always arrive together
    store.activeEnvironmentId().filterNotNull().flatMapLatest { id ->
      combine(
        store.environments(),
        store.urlConfigurations(id),
        store.fallbackConfigurations(),
      ) { environments, urls, fallbacks ->
        environments.find { it.id == id }?.let { Triple(it, urls, fallbacks) }
      }
    }
      .filterNotNull()
      .onEach { (environment, urls, fallbacks) ->
        _state.update { state ->
          state.copy(
            content = state.content?.copy(activeEnvironment = environment, urls = urls, fallbacks = fallbacks)
              ?: ViewState.Content(activeEnvironment = environment, urls = urls, fallbacks = fallbacks)
          )
        }
      }
      .launchIn(scope)
  }

  fun changeEnvironment() {
    scope.launch {
      val environments = store.readEnvironments()
      updateContent { it.copy(showActiveEnvSelector = environments) }
    }
  }

  fun dismissActiveEnvSelector() = updateContent { it.copy(showActiveEnvSelector = null) }

  fun setActiveEnvironment(id: EnvironmentId) {
    dismissActiveEnvSelector()
    scope.launch { store.changeActiveEnvironment(id) }
  }

  fun editPathVariables(id: UrlConfiguration.Id) = updateContent { content ->
    val variables = content.urls.first { it.id == id }.pathVariableValues
      .map { (name, value) -> PathVariableEditorProps.Variable(name = name, value = value) }
    content.copy(editedId = id, showPathVariableEditor = PathVariableEditorProps(variables))
  }

  fun dismissPathVariableEditor() = updateContent { it.copy(showPathVariableEditor = null, editedId = null) }

  fun savePathVariables(variables: List<PathVariableEditorProps.Variable>) {
    val id = editedId()
    dismissPathVariableEditor()
    scope.launch { store.savePathVariables(id, variables.associate { it.name to it.value }) }
  }

  fun editQueryParameters(id: UrlConfiguration.Id) = updateContent { content ->
    val parameters = content.urls.first { it.id == id }.queryParameterValues
      .map { (name, value) -> QueryParameterEditorProps.Parameter(name = name, value = value) }
    content.copy(editedId = id, showQueryParameterEditor = QueryParameterEditorProps(parameters))
  }

  fun dismissQueryParameterEditor() = updateContent { it.copy(showQueryParameterEditor = null, editedId = null) }

  fun saveQueryParameters(parameters: List<QueryParameterEditorProps.Parameter>) {
    val id = editedId()
    dismissQueryParameterEditor()
    scope.launch { store.saveQueryParameters(id, parameters.associate { it.name to it.value }) }
  }

  private fun editedId() = _state.value.content?.editedId ?: error("no editedId in state")

  private fun updateContent(map: (ViewState.Content) -> ViewState.Content) = _state.update { state ->
    state.copy(content = map(state.content ?: error("unexpected: content is null")))
  }
}
