package ru.kode.pathfinder.android.store

import app.cash.sqldelight.async.coroutines.synchronous
import app.cash.sqldelight.driver.native.NativeSqliteDriver
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO

fun SqlDelightStore(): SqlDelightStore =
  SqlDelightStore(NativeSqliteDriver(PathFinderDatabase.Schema.synchronous(), "pathfinder.db"))

internal actual val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
