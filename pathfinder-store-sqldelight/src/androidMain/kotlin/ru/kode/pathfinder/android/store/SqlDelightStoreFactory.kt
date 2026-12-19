package ru.kode.pathfinder.android.store

import android.content.Context
import app.cash.sqldelight.async.coroutines.synchronous
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

fun SqlDelightStore(context: Context): SqlDelightStore =
  SqlDelightStore(AndroidSqliteDriver(PathFinderDatabase.Schema.synchronous(), context, name = "pathfinder.db"))

internal actual val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
