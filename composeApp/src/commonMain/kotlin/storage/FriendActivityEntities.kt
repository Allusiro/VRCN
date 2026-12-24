package com.vrcn.app.storage

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.ColumnInfo
import kotlinx.serialization.Serializable

@Entity(tableName = "friend_activity_generations")
internal data class FriendActivityGenerationEntity(
    @androidx.room.PrimaryKey
    val ownerUserId: String,
    val generation: Long,
    /** 首次记录到完整好友列表的时间；之后才能可靠判断加好友/解除好友。 */
    val friendBaselineEstablishedAtMillis: Long? = null,
)

@Entity(
    tableName = "friend_activity_summaries",
    primaryKeys = ["ownerUserId", "friendUserId"],
    foreignKeys = [
        ForeignKey(
            entity = FriendActivityGenerationEntity::class,
            parentColumns = ["ownerUserId"],
            childColumns = ["ownerUserId"],
            onDelete = ForeignKey.CASCADE,
        )
    ],
    indices = [Index("ownerUserId"), Index(value = ["ownerUserId", "lastSeenTogetherAtMillis"])],
)
@Serializable
internal data class FriendActivitySummaryEntity(
    val ownerUserId: String,
    val friendUserId: String,
    val displayName: String,
    val profileImageUrl: String,
    val lastSeenTogetherAtMillis: Long? = null,
    val meetingCount: Int = 0,
    val togetherDurationMillis: Long = 0L,
    val lastOnlineAtMillis: Long? = null,
    val lastOfflineAtMillis: Long? = null,
    val lastActivityAtMillis: Long? = null,
    /** 最近一次对账时是否仍在当前好友列表中。 */
    @ColumnInfo(defaultValue = "0")
    val isCurrentFriend: Boolean = false,
    /** 当前这段好友关系的开始时间（观察到或导入的最近一次加好友时间）。 */
    val addedAtMillis: Long? = null,
    /** 每位好友最近一次观察到的完整快照，用于下次上线时补记离线期间的变化。 */
    @ColumnInfo(defaultValue = "''")
    val observedLocation: String = "",
    @ColumnInfo(defaultValue = "''")
    val observedStatus: String = "",
    @ColumnInfo(defaultValue = "''")
    val observedStatusDescription: String = "",
    @ColumnInfo(defaultValue = "''")
    val observedBio: String = "",
    @ColumnInfo(defaultValue = "''")
    val observedAvatarImageUrl: String = "",
    @ColumnInfo(defaultValue = "''")
    val observedTravelingToLocation: String = "",
    val observedAtMillis: Long? = null,
)

@Entity(
    tableName = "friend_activity_events",
    foreignKeys = [
        ForeignKey(
            entity = FriendActivityGenerationEntity::class,
            parentColumns = ["ownerUserId"],
            childColumns = ["ownerUserId"],
            onDelete = ForeignKey.CASCADE,
        )
    ],
    indices = [
        Index(value = ["ownerUserId", "occurredAtMillis", "id"]),
        Index(value = ["ownerUserId", "type", "occurredAtMillis", "id"]),
        Index(value = ["ownerUserId", "friendUserId", "occurredAtMillis"]),
    ],
)
@Serializable
internal data class FriendActivityEventEntity(
    @androidx.room.PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val ownerUserId: String,
    val friendUserId: String,
    val displayName: String,
    val profileImageUrl: String,
    val type: String,
    val occurredAtMillis: Long,
    val previousValue: String? = null,
    val currentValue: String? = null,
    val worldId: String? = null,
    val worldName: String? = null,
    val accessType: String? = null,
    @ColumnInfo(defaultValue = "''")
    val location: String = "",
    /** 由下次上线时与上次快照对比补记，真实发生时间未知。 */
    @ColumnInfo(defaultValue = "0")
    val offlineReconciled: Boolean = false,
)

@Entity(
    tableName = "friend_activity_sessions",
    foreignKeys = [
        ForeignKey(
            entity = FriendActivityGenerationEntity::class,
            parentColumns = ["ownerUserId"],
            childColumns = ["ownerUserId"],
            onDelete = ForeignKey.CASCADE,
        )
    ],
    indices = [
        Index("ownerUserId"),
        Index(value = ["ownerUserId", "friendUserId", "startedAtMillis"]),
        Index(value = ["ownerUserId", "endedAtMillis"]),
    ],
)
@Serializable
internal data class FriendActivitySessionEntity(
    @androidx.room.PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val ownerUserId: String,
    val friendUserId: String,
    val displayName: String,
    val profileImageUrl: String,
    val startedAtMillis: Long,
    val endedAtMillis: Long? = null,
    val durationMillis: Long = 0L,
    val worldId: String,
    val worldName: String? = null,
    val accessType: String,
    val announced: Boolean,
    @ColumnInfo(defaultValue = "''")
    val location: String = "",
)
