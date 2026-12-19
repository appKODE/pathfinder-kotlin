package ru.kode.pathfinder.android.store

import app.cash.sqldelight.async.coroutines.synchronous
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.native.inMemoryDriver

internal actual suspend fun createTestDriver(): SqlDriver = inMemoryDriver(PathFinderDatabase.Schema.synchronous())
