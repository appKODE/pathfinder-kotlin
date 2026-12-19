package ru.kode.pathfinder.ui

import ru.kode.pathfinder.EnvironmentFallbackConfiguration
import ru.kode.pathfinder.UrlConfiguration
import ru.kode.pathfinder.UrlSpec
import ru.kode.pathfinder.test.configurationId
import ru.kode.pathfinder.test.dev
import ru.kode.pathfinder.test.login
import ru.kode.pathfinder.test.users
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class TextsTest {
  private fun url(baseUrlKey: String?) = UrlConfiguration(
    configurationId(dev, users),
    "users",
    "User",
    UrlSpec.HttpMethod.GET,
    emptyMap(),
    emptyMap(),
    baseUrlKey
  )

  @Test
  fun host_is_shown_only_for_an_own_base_url() {
    assertNull(Texts.host(url(baseUrlKey = null), dev.additionalBaseUrls))
    assertEquals("auth.dev.example.com", Texts.host(url(login.baseUrlKey), dev.additionalBaseUrls))
    assertEquals("unknown", Texts.host(url("unknown"), dev.additionalBaseUrls))
  }

  @Test
  fun values_skip_empty_ones() {
    assertEquals(Texts.NO_VALUES, Texts.values(mapOf("a" to "", "b" to "")))
    assertEquals("b=2", Texts.values(mapOf("a" to "", "b" to "2")))
    assertEquals("a=1, b=2", Texts.values(mapOf("a" to "1", "b" to "2")))
  }

  @Test
  fun fallback() {
    val fallback = EnvironmentFallbackConfiguration("A", listOf("https://a0", "https://a1"), 1000)
    assertEquals("A, timeout 1000 ms", Texts.fallbackTitle(fallback))
    assertEquals("https://a0\nhttps://a1", Texts.fallbackBaseUrls(fallback))
  }
}
