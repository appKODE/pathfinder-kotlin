package ru.kode.pathfinder.android.store

import app.cash.sqldelight.async.coroutines.await
import app.cash.sqldelight.db.SqlDriver
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

/**
 * Creates the schema in a new database of the asynchronous web [driver] and the store over it. Create the driver
 * with `WebWorkerDriver` over the sql.js worker (`@cashapp/sqldelight-sqljs-worker`), see the SQLDelight docs;
 * its database lives in memory, so values do not survive a page reload.
 */
suspend fun createSqlDelightStore(driver: SqlDriver): SqlDelightStore {
  PathFinderDatabase.Schema.create(driver).await()
  return SqlDelightStore(driver)
}

internal actual val ioDispatcher: CoroutineDispatcher = Dispatchers.Default
