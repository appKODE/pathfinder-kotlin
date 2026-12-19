package ru.kode.pathfinder.ui

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import ru.kode.pathfinder.test.FakeStore
import ru.kode.pathfinder.test.configurationId
import ru.kode.pathfinder.test.dev
import ru.kode.pathfinder.test.login
import ru.kode.pathfinder.test.prod
import ru.kode.pathfinder.test.testConfiguration
import ru.kode.pathfinder.test.users
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class UrlListModelTest {
  private val store = FakeStore()

  private fun test(body: suspend TestScope.(UrlListModel) -> Unit) = runTest {
    store.saveConfiguration(testConfiguration)
    val model = UrlListModel(store, backgroundScope)
    model.awaitContent { it.urls.isNotEmpty() }
    body(model)
  }

  @Test
  fun initial_content_shows_the_active_environment_and_its_urls() = test { model ->
    val content = model.awaitContent { true }

    assertEquals(dev, content.activeEnvironment)
    assertEquals(listOf(configurationId(dev, users), configurationId(dev, login)), content.urls.map { it.id })
    assertNull(content.showActiveEnvSelector)
  }

  @Test
  fun environment_selector_is_shown_and_dismissed() = test { model ->
    model.changeEnvironment()
    assertEquals(listOf(dev, prod), model.awaitContent { it.showActiveEnvSelector != null }.showActiveEnvSelector)

    model.dismissActiveEnvSelector()
    model.awaitContent { it.showActiveEnvSelector == null }
  }

  @Test
  fun selecting_an_environment_hides_the_selector_and_switches_the_store() = test { model ->
    model.changeEnvironment()
    model.awaitContent { it.showActiveEnvSelector != null }

    model.setActiveEnvironment(prod.id)

    val content = model.awaitContent {
      it.activeEnvironment == prod &&
        it.urls.all { url -> url.id.value.startsWith("prod_") }
    }
    assertNull(content.showActiveEnvSelector)
    assertEquals(prod.id, store.readActiveEnvironmentId())
  }

  @Test
  fun path_variables_are_edited_saved_closing_the_editor_and_dismissed() = test { model ->
    val id = configurationId(dev, users)

    model.editPathVariables(id)
    val editing = model.awaitContent { it.showPathVariableEditor != null }
    assertEquals(id, editing.editedId)
    assertEquals(listOf(PathVariableEditorProps.Variable("id", "")), editing.showPathVariableEditor?.variables)

    model.savePathVariables(listOf(PathVariableEditorProps.Variable("id", "42")))
    val saved = model.awaitContent { content ->
      content.urls.first { it.id == id }.pathVariableValues ==
        mapOf("id" to "42")
    }
    assertNull(saved.showPathVariableEditor)
    assertNull(saved.editedId)

    model.editPathVariables(id)
    model.awaitContent { it.showPathVariableEditor != null }
    model.dismissPathVariableEditor()
    assertNull(model.awaitContent { it.showPathVariableEditor == null }.editedId)
  }

  @Test
  fun query_parameters_are_edited_saved_closing_the_editor_and_dismissed() = test { model ->
    val id = configurationId(dev, users)

    model.editQueryParameters(id)
    val editing = model.awaitContent { it.showQueryParameterEditor != null }
    assertEquals(id, editing.editedId)
    assertEquals(listOf(QueryParameterEditorProps.Parameter("lang", "")), editing.showQueryParameterEditor?.parameters)

    model.saveQueryParameters(listOf(QueryParameterEditorProps.Parameter("lang", "en")))
    val saved = model.awaitContent { content ->
      content.urls.first { it.id == id }.queryParameterValues ==
        mapOf("lang" to "en")
    }
    assertNull(saved.showQueryParameterEditor)
    assertNull(saved.editedId)

    model.editQueryParameters(id)
    model.awaitContent { it.showQueryParameterEditor != null }
    model.dismissQueryParameterEditor()
    assertNull(model.awaitContent { it.showQueryParameterEditor == null }.editedId)
  }

  @Test
  fun active_environment_changed_outside_the_panel_is_shown() = test { model ->
    store.changeActiveEnvironment(prod.id)

    model.awaitContent { it.activeEnvironment == prod && it.urls.all { url -> url.id.value.startsWith("prod_") } }
  }

  private suspend fun UrlListModel.awaitContent(predicate: (ViewState.Content) -> Boolean): ViewState.Content =
    state.mapNotNull { it.content }.first(predicate)
}
