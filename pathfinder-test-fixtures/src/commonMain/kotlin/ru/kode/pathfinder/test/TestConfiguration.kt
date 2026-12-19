package ru.kode.pathfinder.test

import ru.kode.pathfinder.Configuration
import ru.kode.pathfinder.Environment
import ru.kode.pathfinder.EnvironmentId
import ru.kode.pathfinder.UrlConfiguration
import ru.kode.pathfinder.UrlSpec

val dev = Environment(
  id = EnvironmentId("dev"),
  name = "Dev",
  baseUrl = "https://dev.example.com",
  queryParameters = setOf("lang"),
  additionalBaseUrls = mapOf("auth" to "https://auth.dev.example.com/v1"),
)
val prod = Environment(id = EnvironmentId("prod"), name = "Prod", baseUrl = "https://example.com")
val users = UrlSpec(pathTemplate = "users/{id}", httpMethod = UrlSpec.HttpMethod.GET, name = "User")
val login = UrlSpec(
  pathTemplate = "login",
  httpMethod = UrlSpec.HttpMethod.POST,
  name = "Login",
  baseUrlKey = "auth",
)
val testConfiguration = Configuration(
  environments = listOf(dev, prod),
  urlSpecs = listOf(users, login),
  defaultEnvironmentId = dev.id,
)

// FakeStore id format
fun configurationId(environment: Environment, spec: UrlSpec) =
  UrlConfiguration.Id("${environment.id.value}_${spec.id.value}")
