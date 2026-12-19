package ru.kode.pathfinder.android.store

import app.cash.sqldelight.async.coroutines.synchronous
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import java.util.Properties

/**
 * Store in the SQLite database [url], e.g. `jdbc:sqlite:pathfinder.db`. In memory by default.
 */
fun SqlDelightStore(url: String = JdbcSqliteDriver.IN_MEMORY): SqlDelightStore =
  SqlDelightStore(JdbcSqliteDriver(url, Properties(), PathFinderDatabase.Schema.synchronous()))

internal actual val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
