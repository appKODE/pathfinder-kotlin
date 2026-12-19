package ru.kode.pathfinder.ui.compose

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.runComposeUiTest
import ru.kode.pathfinder.EnvironmentFallbackConfiguration
import ru.kode.pathfinder.test.FakeStore
import ru.kode.pathfinder.test.dev
import ru.kode.pathfinder.test.prod
import ru.kode.pathfinder.test.testConfiguration
import ru.kode.pathfinder.test.users
import kotlin.test.Test
import kotlin.test.assertEquals

// the same scenarios as the Robolectric test of pathfinder-android-ui-compose
@OptIn(ExperimentalTestApi::class)
class UrlListUiTest {
  private val store = FakeStore()

  private fun test(body: suspend ComposeUiTest.() -> Unit) = runComposeUiTest {
    store.saveConfiguration(testConfiguration)
    val controller = ConfigurationPanelController(store)
    setContent { controller.Content() }
    waitForText("users/{id}")
    body()
  }

  @Test
  fun renders_the_active_environment_and_urls_with_the_host_of_an_additional_base_url() = test {
    onNodeWithText("Active Environment").assertExists()
    onNodeWithText("Dev").assertExists()
    onNodeWithText("User").assertExists()
    onNodeWithText("login").assertExists()
    onNodeWithText("Login").assertExists()
    // only the url with a baseUrlKey shows a host
    onNodeWithText("auth.dev.example.com").assertExists()
    onNodeWithText("dev.example.com").assertDoesNotExist()
  }

  @Test
  fun tapping_a_url_expands_and_collapses_its_details() = test {
    onNodeWithText("Path variables:").assertDoesNotExist()

    onNodeWithText("users/{id}").performClick()
    onNodeWithText("Path variables:").assertExists()
    onNodeWithText("Query parameters:").assertExists()
    assertEquals(2, onAllNodesWithText("Not defined").fetchSemanticsNodes().size)

    onNodeWithText("users/{id}").performClick()
    onNodeWithText("Path variables:").assertDoesNotExist()
  }

  @Test
  fun path_variables_are_edited_in_a_dialog_and_saved() = test {
    onNodeWithText("users/{id}").performClick()
    onAllNodesWithText("Edit")[0].performClick()
    waitForText("Edit variables")

    onNode(hasSetTextAction()).performTextReplacement("42")
    onNodeWithText("Save").performClick()

    waitForText("id=42")
    onNodeWithText("Edit variables").assertDoesNotExist()
    assertEquals(mapOf("id" to "42"), store.readUrlConfiguration(users.id, dev.id)?.pathVariableValues)
  }

  @Test
  fun query_parameters_are_edited_in_a_dialog_and_saved() = test {
    onNodeWithText("users/{id}").performClick()
    onAllNodesWithText("Edit")[1].performClick()
    waitForText("Edit parameters")

    onNode(hasSetTextAction() and hasText("lang")).performTextReplacement("en")
    onNodeWithText("Save").performClick()

    waitForText("lang=en")
    onNodeWithText("Edit parameters").assertDoesNotExist()
  }

  @Test
  fun cancel_closes_the_editors_without_saving() = test {
    onNodeWithText("users/{id}").performClick()

    onAllNodesWithText("Edit")[0].performClick()
    waitForText("Edit variables")
    onNode(hasSetTextAction()).performTextReplacement("42")
    onNodeWithText("Cancel").performClick()
    waitForNoText("Edit variables")

    onAllNodesWithText("Edit")[1].performClick()
    waitForText("Edit parameters")
    onNodeWithText("Cancel").performClick()
    waitForNoText("Edit parameters")

    assertEquals(2, onAllNodesWithText("Not defined").fetchSemanticsNodes().size)
  }

  @Test
  fun environment_is_changed_in_the_selector() = test {
    onNodeWithText("Change").performClick()
    waitForText("Change environment")

    onNodeWithText("Prod").performClick()

    waitForText("Prod")
    waitForNoText("Change environment")
    onNodeWithText("auth.dev.example.com").assertDoesNotExist()
    assertEquals(prod.id, store.readActiveEnvironmentId())
  }

  @Test
  fun shows_fallback_base_urls() = test {
    onNodeWithText("Fallback base urls").assertDoesNotExist()

    store.saveFallbackConfigurations(
      listOf(EnvironmentFallbackConfiguration("A", listOf("https://a0.test", "https://a1.test"), 1000))
    )

    waitForText("Fallback base urls")
    onNodeWithText("A, timeout 1000 ms").assertExists()
    onNodeWithText("https://a0.test\nhttps://a1.test").assertExists()
  }

  private fun ComposeUiTest.waitForText(text: String) = waitUntil(timeoutMillis = 10_000) {
    onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty()
  }

  private fun ComposeUiTest.waitForNoText(text: String) = waitUntil(timeoutMillis = 10_000) {
    onAllNodesWithText(text).fetchSemanticsNodes().isEmpty()
  }
}
