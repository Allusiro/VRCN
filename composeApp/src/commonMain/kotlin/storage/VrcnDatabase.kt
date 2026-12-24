package com.vrcn.app.storage

import androidx.room.ConstructedBy
import androidx.room.DeleteTable
import androidx.room.migration.AutoMigrationSpec
import androidx.room.AutoMigration
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.RoomDatabaseConstructor

@Database(
    entities = [
        FriendActivityGenerationEntity::class,
        FriendActivitySummaryEntity::class,
        FriendActivityEventEntity::class,
        FriendActivitySessionEntity::class,
        CachedBlobEntity::class,
        ImportedStatisticsRowEntity::class,
    ],
    version = 8,
    autoMigrations = [
        AutoMigration(from = 1, to = 2),
        AutoMigration(from = 2, to = 3),
        // 3 引入过 user_profile_caches 专表，4 统一到 cached_blobs，专表删除。
        AutoMigration(from = 3, to = 4, spec = DropUserProfileCacheTable::class),
        AutoMigration(from = 4, to = 5),
        AutoMigration(from = 5, to = 6),
        // 7 为好友关系对账增加基线时间、当前好友标记与加好友时间。
        AutoMigration(from = 6, to = 7),
        // 8 持久化最近好友快照与离线补记标记，供下次上线对账离线期间变化。
        AutoMigration(from = 7, to = 8),
    ],
    exportSchema = true,
)
@ConstructedBy(VrcnDatabaseConstructor::class)
internal abstract class VrcnDatabase : RoomDatabase() {
    abstract fun friendActivityDao(): FriendActivityDao

    abstract fun cachedBlobDao(): CachedBlobDao
}

@DeleteTable(tableName = "user_profile_caches")
internal class DropUserProfileCacheTable : AutoMigrationSpec

@Suppress("NO_ACTUAL_FOR_EXPECT")
internal expect object VrcnDatabaseConstructor : RoomDatabaseConstructor<VrcnDatabase> {
    override fun initialize(): VrcnDatabase
}
