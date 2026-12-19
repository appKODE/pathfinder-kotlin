package ru.kode.pathfinder.android.store

import app.cash.sqldelight.async.coroutines.await
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.worker.WebWorkerDriver
import org.w3c.dom.Worker

internal actual suspend fun createTestDriver(): SqlDriver =
  WebWorkerDriver(Worker(js("""new URL("@cashapp/sqldelight-sqljs-worker/sqljs.worker.js", import.meta.url)""")))
    .also { PathFinderDatabase.Schema.create(it).await() }
