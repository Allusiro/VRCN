package com.vrcn.app.storage

import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.SQLiteDriver
import com.vrcn.app.AppPlatform
import com.vrcn.app.di.modules.desktopSettingsDirectory

internal actual fun statisticsSQLiteDriver(): SQLiteDriver = BundledSQLiteDriver()

internal actual fun platformVrcnDatabaseBuilder(
    appPlatform: AppPlatform,
): RoomDatabase.Builder<VrcnDatabase> = Room.databaseBuilder<VrcnDatabase>(
    name = (desktopSettingsDirectory() / VRCN_DATABASE_NAME).toString(),
).setDriver(BundledSQLiteDriver())
