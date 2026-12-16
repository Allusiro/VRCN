package com.vrcn.app.storage

import androidx.room.RoomDatabase
import androidx.sqlite.SQLiteDriver
import com.vrcn.app.AppPlatform
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO

internal const val VRCN_DATABASE_NAME = "vrcn.db"

internal expect fun platformVrcnDatabaseBuilder(
    appPlatform: AppPlatform,
): RoomDatabase.Builder<VrcnDatabase>

internal expect fun statisticsSQLiteDriver(): SQLiteDriver

internal fun buildVrcnDatabase(builder: RoomDatabase.Builder<VrcnDatabase>): VrcnDatabase =
    builder
        .setQueryCoroutineContext(Dispatchers.IO)
        .build()
