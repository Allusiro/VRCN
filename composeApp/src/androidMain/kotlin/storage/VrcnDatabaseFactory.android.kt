package com.vrcn.app.storage

import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.driver.AndroidSQLiteDriver
import androidx.sqlite.SQLiteDriver
import com.vrcn.app.AndroidAppPlatform
import com.vrcn.app.AppPlatform

internal actual fun statisticsSQLiteDriver(): SQLiteDriver = AndroidSQLiteDriver()

internal actual fun platformVrcnDatabaseBuilder(
    appPlatform: AppPlatform,
): RoomDatabase.Builder<VrcnDatabase> {
    val context = (appPlatform as AndroidAppPlatform).context
    return Room.databaseBuilder(
        context = context,
        klass = VrcnDatabase::class.java,
        name = context.getDatabasePath(VRCN_DATABASE_NAME).absolutePath,
    ).setDriver(AndroidSQLiteDriver())
}
