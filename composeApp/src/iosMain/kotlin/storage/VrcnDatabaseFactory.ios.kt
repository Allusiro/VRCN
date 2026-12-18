package com.vrcn.app.storage

import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.SQLiteDriver
import com.vrcn.app.AppPlatform
import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSApplicationSupportDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSSearchPathForDirectoriesInDomains
import platform.Foundation.NSUserDomainMask

internal actual fun statisticsSQLiteDriver(): SQLiteDriver = BundledSQLiteDriver()

@OptIn(ExperimentalForeignApi::class)
internal actual fun platformVrcnDatabaseBuilder(
    appPlatform: AppPlatform,
): RoomDatabase.Builder<VrcnDatabase> {
    val applicationSupport = NSSearchPathForDirectoriesInDomains(
        directory = NSApplicationSupportDirectory,
        domainMask = NSUserDomainMask,
        expandTilde = true,
    ).first() as String
    val directory = "$applicationSupport/VRCN"
    NSFileManager.defaultManager.createDirectoryAtPath(
        path = directory,
        withIntermediateDirectories = true,
        attributes = null,
        error = null,
    )
    return Room.databaseBuilder<VrcnDatabase>(name = "$directory/$VRCN_DATABASE_NAME")
        .setDriver(BundledSQLiteDriver())
}
