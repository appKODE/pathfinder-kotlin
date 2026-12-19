package ru.kode.pathfinder.android.store

import app.cash.sqldelight.async.coroutines.awaitAsList
import app.cash.sqldelight.async.coroutines.awaitAsOneOrNull
import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import app.cash.sqldelight.coroutines.mapToOneOrNull
import app.cash.sqldelight.db.SqlDriver
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import ru.kode.pathfinder.Configuration
import ru.kode.pathfinder.Environment
import ru.kode.pathfinder.EnvironmentFallbackConfiguration
import ru.kode.pathfinder.EnvironmentId
import ru.kode.pathfinder.Store
import ru.kode.pathfinder.UrlConfiguration
import ru.kode.pathfinder.UrlSpec
import ru.kode.pathfinder.UrlSpecId
import ru.kode.pathfinder.android.store.adapter.StringListColumnAdapter
import ru.kode.pathfinder.android.store.adapter.StringMapColumnAdapter
import ru.kode.pathfinder.android.store.mapper.mapToEnvironmentDomainModel
import ru.kode.pathfinder.android.store.mapper.toDomainModel
import ru.kode.pathfinder.android.store.mapper.toStorageModel
import ru.kode.pathfinder.android.store.mapper.toUrlConfigurationStorageModel
import ru.kode.pathfinder.android.store.Environment as EnvironmentStorageModel
import ru.kode.pathfinder.android.store.FallbackConfiguration as FallbackConfigurationStorageModel

/**
 * [Store] backed by SQLDelight. Create the [driver] with `PathFinderDatabase.Schema.synchronous()` (the schema is
 * asynchronous, to support web), or use the platform factory: `SqlDelightStore(context)` (Android),
 * `SqlDelightStore()` (Apple), `SqlDelightStore(url)` (JVM), `createSqlDelightStore(driver)` (web).
 */
class SqlDelightStore(driver: SqlDriver) : Store {

  private val database = PathFinderDatabase(
    driver,
    EnvironmentAdapter = EnvironmentStorageModel.Adapter(
      queryParametersAdapter = StringListColumnAdapter(separator = ":::"),
      additionalBaseUrlsAdapter = StringMapColumnAdapter(),
    ),
  )

  override suspend fun saveConfiguration(configuration: Configuration) {
    withContext(ioDispatcher) {
      val version = database.configurationQueries.findVersion().awaitAsOneOrNull()?.version
      val newVersion = configuration.computeChecksum()
      if (version == null || version != newVersion) {
        if (version != null) {
          println("pathfinder: initializing new configuration, replacing after change")
        } else {
          println("pathfinder: initializing new configuration")
        }
        replaceConfiguration(configuration, newVersion)
      }
    }
  }

  // Does not touch the configuration version: it always is a checksum of the declared configuration,
  // so runtime changes survive app restarts until the declared configuration changes.
  override suspend fun replaceEnvironment(environment: Environment) {
    withContext(ioDispatcher) {
      database.transaction {
        val isNew = database.environmentQueries.findById(environment.id.value).awaitAsOneOrNull() == null
        database.environmentQueries.insertOne(environment.toStorageModel())
        if (isNew) {
          val urlSpecs = database.urlConfigurationQueries
            .findAllSpecs { pathTemplate, name, httpMethod, baseUrlKey ->
              UrlSpec(
                pathTemplate = pathTemplate,
                httpMethod = httpMethod.toDomainModel(),
                name = name,
                baseUrlKey = baseUrlKey,
              )
            }
            .awaitAsList()
          saveInitialUrlConfigurations(environment, urlSpecs)
        }
      }
    }
  }

  private suspend fun replaceConfiguration(configuration: Configuration, newVersion: String) {
    database.transaction {
      val previousEnvironmentId =
        database.configurationQueries.findActiveEnvironment().awaitAsOneOrNull()
      val activeEnvironmentId =
        configuration.environments.find { it.id.value == previousEnvironmentId }?.id
          ?: configuration.defaultEnvironmentId

      database.environmentQueries.deleteAll().await()

      database.configurationQueries.upsertVersion(
        version = newVersion,
        activeEnvironmentId = activeEnvironmentId.value
      ).await()
      configuration.environments.forEach { environment ->
        database.environmentQueries.insertOne(environment.toStorageModel())
        saveInitialUrlConfigurations(environment, configuration.urlSpecs)
      }
    }
  }

  private suspend fun saveInitialUrlConfigurations(environment: Environment, urlSpecs: List<UrlSpec>) {
    urlSpecs.forEach { spec ->
      val configuration = spec.toUrlConfigurationStorageModel(environment.id)
      database.urlConfigurationQueries.insertOne(configuration)
      environment.queryParameters?.forEach { name ->
        database.queryParameterQueries.insertOne(
          QueryParameter(
            configuration.id,
            name,
            value_ = "",
            createdAt = currentTimeMillis(),
            updatedAt = currentTimeMillis(),
          )
        )
      }
      spec.pathVariables.forEach { name ->
        database.pathVariableQueries.insertOne(
          PathVariable(
            configuration.id,
            name,
            value_ = "",
            createdAt = currentTimeMillis(),
            updatedAt = currentTimeMillis(),
          )
        )
      }
    }
  }

  override suspend fun changeActiveEnvironment(id: EnvironmentId) {
    withContext(ioDispatcher) {
      database.configurationQueries.upsertActiveEnvironmentId(id.value).await()
    }
  }

  override fun activeEnvironmentId(): Flow<EnvironmentId?> = database.configurationQueries
    .findActiveEnvironment()
    .asFlow()
    .mapToOneOrNull(ioDispatcher)
    .map { it?.let(::EnvironmentId) }

  override suspend fun readActiveEnvironmentId(): EnvironmentId? = withContext(ioDispatcher) {
    database.configurationQueries.findActiveEnvironment().awaitAsOneOrNull()
      ?.let(::EnvironmentId)
  }

  override fun environments(): Flow<List<Environment>> = database.environmentQueries
    .findAll(::mapToEnvironmentDomainModel)
    .asFlow()
    .mapToList(ioDispatcher)

  override suspend fun readEnvironments(): List<Environment> = withContext(ioDispatcher) {
    database.environmentQueries
      .findAll(::mapToEnvironmentDomainModel)
      .awaitAsList()
  }

  override suspend fun readEnvironmentById(id: EnvironmentId): Environment? = withContext(ioDispatcher) {
    database.environmentQueries
      .findById(id.value, ::mapToEnvironmentDomainModel)
      .awaitAsOneOrNull()
  }

  override fun urlConfigurations(environmentId: EnvironmentId): Flow<List<UrlConfiguration>> = combine(
    database.urlConfigurationQueries
      .findByEnvironmentId(environmentId.value).asFlow().mapToList(ioDispatcher),
    database.pathVariableQueries.findAll().asFlow().mapToList(ioDispatcher),
    database.queryParameterQueries.findAll().asFlow().mapToList(ioDispatcher),
  ) { configurations, pathVariables, queryParameters ->
    configurations.map { configuration ->
      UrlConfiguration(
        id = UrlConfiguration.Id(configuration.id),
        pathTemplate = configuration.pathTemplate,
        name = configuration.name,
        httpMethod = configuration.httpMethod.toDomainModel(),
        pathVariableValues = pathVariables
          .filter { it.urlConfigurationId == configuration.id }
          .associateBy({ it.name }, { it.value_ }),
        queryParameterValues = queryParameters
          .filter { it.urlConfigurationId == configuration.id }
          .associateBy({ it.name }, { it.value_ }),
        baseUrlKey = configuration.baseUrlKey,
      )
    }
  }

  override suspend fun readUrlConfiguration(urlSpecId: UrlSpecId, environmentId: EnvironmentId): UrlConfiguration? =
    withContext(ioDispatcher) {
      val configurationSM = database.urlConfigurationQueries
        .findByEnvironmentAndSpecId(environmentId.value, urlSpecId.value)
        .awaitAsOneOrNull()
      if (configurationSM != null) {
        val pathVariables = database.pathVariableQueries
          .findByConfigurationId(configurationSM.id)
          .awaitAsList()
        val queryParameters = database.queryParameterQueries
          .findByConfigurationId(configurationSM.id)
          .awaitAsList()
        configurationSM.toDomainModel(pathVariables, queryParameters)
      } else {
        null
      }
    }

  override suspend fun savePathVariables(id: UrlConfiguration.Id, pathVariableValues: Map<String, String>) {
    withContext(ioDispatcher) {
      database.transaction {
        pathVariableValues.entries.forEach { (name, value) ->
          database.pathVariableQueries.updateOne(
            name = name,
            value = value,
            urlConfigurationId = id.value,
            updatedAt = currentTimeMillis(),
          )
        }
      }
    }
  }

  override suspend fun saveQueryParameters(id: UrlConfiguration.Id, queryParameterValues: Map<String, String>) {
    withContext(ioDispatcher) {
      database.transaction {
        queryParameterValues.entries.forEach { (name, value) ->
          database.queryParameterQueries.updateOne(
            name = name,
            value = value,
            urlConfigurationId = id.value,
            updatedAt = currentTimeMillis(),
          )
        }
      }
    }
  }

  override suspend fun saveFallbackConfigurations(configurations: List<EnvironmentFallbackConfiguration>) {
    withContext(ioDispatcher) {
      database.transaction {
        database.fallbackConfigurationQueries.deleteAll()
        configurations.forEach {
          database.fallbackConfigurationQueries.insertOne(
            FallbackConfigurationStorageModel(it.key, it.baseUrls.joinToString("\n"), it.requestTimeout)
          )
        }
      }
    }
  }

  override fun fallbackConfigurations(): Flow<List<EnvironmentFallbackConfiguration>> =
    database.fallbackConfigurationQueries
      .findAll { key, baseUrls, requestTimeout ->
        EnvironmentFallbackConfiguration(key, baseUrls.split("\n").filter { it.isNotEmpty() }, requestTimeout)
      }
      .asFlow()
      .mapToList(ioDispatcher)

  override suspend fun saveLastSuccessfulFallbackUrl(key: String, baseUrl: String) {
    withContext(ioDispatcher) {
      database.lastSuccessfulFallbackQueries.upsert(LastSuccessfulFallback(key, baseUrl))
    }
  }

  override fun lastSuccessfulFallbackUrls(): Flow<Map<String, String>> = database.lastSuccessfulFallbackQueries
    .findAll()
    .asFlow()
    .mapToList(ioDispatcher)
    .map { list -> list.associate { it.fallbackKey to it.baseUrl } }
}

// Dispatchers.IO, or Dispatchers.Default on web which has no IO and whose driver is asynchronous anyway
internal expect val ioDispatcher: CoroutineDispatcher
