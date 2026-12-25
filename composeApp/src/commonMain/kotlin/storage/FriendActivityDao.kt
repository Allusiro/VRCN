package com.vrcn.app.storage

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.vrcn.app.service.FriendActivityAccessType
import com.vrcn.app.service.FriendActivityBatch
import com.vrcn.app.service.FriendActivityEventDraft
import com.vrcn.app.service.FriendActivityEventType
import com.vrcn.app.service.FriendActivityObservation
import com.vrcn.app.service.FriendMeetingChange
import com.vrcn.app.service.accessType
import com.vrcn.app.service.activityInstanceKey
import com.vrcn.app.service.friendActivityInstanceKey
import com.vrcn.app.service.friendActivityStatusValue
import com.vrcn.app.service.statusValue
import kotlinx.coroutines.flow.Flow

internal data class FriendActivityWriteToken(
    val ownerUserId: String,
    val generation: Long,
)

@Dao
internal interface FriendActivityDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertGeneration(entity: FriendActivityGenerationEntity)

    @Query("SELECT generation FROM friend_activity_generations WHERE ownerUserId = :ownerUserId")
    suspend fun generation(ownerUserId: String): Long?

    @Query("SELECT * FROM friend_activity_generations WHERE ownerUserId = :ownerUserId")
    suspend fun generationRow(ownerUserId: String): FriendActivityGenerationEntity?

    @Query(
        "UPDATE friend_activity_generations SET friendBaselineEstablishedAtMillis = :establishedAtMillis " +
            "WHERE ownerUserId = :ownerUserId AND friendBaselineEstablishedAtMillis IS NULL"
    )
    suspend fun establishFriendBaseline(ownerUserId: String, establishedAtMillis: Long)

    @Query("UPDATE friend_activity_generations SET friendBaselineEstablishedAtMillis = NULL WHERE ownerUserId = :ownerUserId")
    suspend fun resetFriendBaseline(ownerUserId: String)

    @Query("UPDATE friend_activity_generations SET friendBaselineEstablishedAtMillis = NULL")
    suspend fun resetAllFriendBaselines()

    @Query("UPDATE friend_activity_generations SET generation = generation + 1 WHERE ownerUserId = :ownerUserId")
    suspend fun incrementGeneration(ownerUserId: String)

    @Query("UPDATE friend_activity_generations SET generation = generation + 1")
    suspend fun incrementAllGenerations()

    @Query("SELECT * FROM friend_activity_summaries WHERE ownerUserId = :ownerUserId")
    suspend fun summaries(ownerUserId: String): List<FriendActivitySummaryEntity>

    @Query("SELECT * FROM friend_activity_summaries WHERE ownerUserId = :ownerUserId AND friendUserId = :friendUserId")
    suspend fun summary(ownerUserId: String, friendUserId: String): FriendActivitySummaryEntity?

    @Query("SELECT * FROM friend_activity_summaries WHERE ownerUserId = :ownerUserId AND friendUserId = :friendUserId")
    fun observeSummary(ownerUserId: String, friendUserId: String): Flow<FriendActivitySummaryEntity?>

    @Query(
        "SELECT * FROM friend_activity_summaries " +
            "WHERE ownerUserId = :ownerUserId AND lastSeenTogetherAtMillis >= :sinceMillis " +
            "ORDER BY lastSeenTogetherAtMillis DESC LIMIT :limit"
    )
    fun observeRecentTogether(
        ownerUserId: String,
        sinceMillis: Long,
        limit: Int,
    ): Flow<List<FriendActivitySummaryEntity>>

    @Upsert
    suspend fun upsertSummaries(summaries: List<FriendActivitySummaryEntity>)

    @Insert
    suspend fun insertEvents(events: List<FriendActivityEventEntity>)

    @Query(
        "SELECT * FROM friend_activity_events " +
            "WHERE ownerUserId = :ownerUserId AND friendUserId = :friendUserId " +
            "ORDER BY occurredAtMillis DESC, id DESC LIMIT :limit"
    )
    fun observeEvents(
        ownerUserId: String,
        friendUserId: String,
        limit: Int,
    ): Flow<List<FriendActivityEventEntity>>

    @Query(
        "SELECT * FROM friend_activity_events " +
            "WHERE ownerUserId = :ownerUserId " +
            "ORDER BY occurredAtMillis DESC, id DESC LIMIT :limit OFFSET :offset"
    )
    fun observeAllEvents(
        ownerUserId: String,
        limit: Int,
        offset: Int,
    ): Flow<List<FriendActivityEventEntity>>

    @Query(
        "SELECT * FROM friend_activity_events " +
            "WHERE ownerUserId = :ownerUserId AND type IN (:types) " +
            "ORDER BY occurredAtMillis DESC, id DESC LIMIT :limit OFFSET :offset"
    )
    fun observeAllEventsByTypes(
        ownerUserId: String,
        types: List<String>,
        limit: Int,
        offset: Int,
    ): Flow<List<FriendActivityEventEntity>>

    @Query(
        "SELECT * FROM friend_activity_events " +
            "WHERE ownerUserId = :ownerUserId AND " +
            "(occurredAtMillis < :beforeOccurredAtMillis OR " +
            "(occurredAtMillis = :beforeOccurredAtMillis AND id < :beforeId)) " +
            "ORDER BY occurredAtMillis DESC, id DESC LIMIT :limit"
    )
    fun observeAllEventsBefore(
        ownerUserId: String,
        beforeOccurredAtMillis: Long,
        beforeId: Long,
        limit: Int,
    ): Flow<List<FriendActivityEventEntity>>

    @Query(
        "SELECT * FROM friend_activity_events " +
            "WHERE ownerUserId = :ownerUserId AND type IN (:types) AND " +
            "(occurredAtMillis < :beforeOccurredAtMillis OR " +
            "(occurredAtMillis = :beforeOccurredAtMillis AND id < :beforeId)) " +
            "ORDER BY occurredAtMillis DESC, id DESC LIMIT :limit"
    )
    fun observeAllEventsByTypesBefore(
        ownerUserId: String,
        types: List<String>,
        beforeOccurredAtMillis: Long,
        beforeId: Long,
        limit: Int,
    ): Flow<List<FriendActivityEventEntity>>

    @Query(
        "SELECT * FROM friend_activity_events " +
            "WHERE ownerUserId = :ownerUserId AND " +
            "(occurredAtMillis > :oldestOccurredAtMillis OR " +
            "(occurredAtMillis = :oldestOccurredAtMillis AND id >= :oldestId)) " +
            "ORDER BY occurredAtMillis DESC, id DESC LIMIT :limit"
    )
    fun observeAllEventsThrough(
        ownerUserId: String,
        oldestOccurredAtMillis: Long,
        oldestId: Long,
        limit: Int,
    ): Flow<List<FriendActivityEventEntity>>

    @Query(
        "SELECT * FROM friend_activity_events " +
            "WHERE ownerUserId = :ownerUserId AND type IN (:types) AND " +
            "(occurredAtMillis > :oldestOccurredAtMillis OR " +
            "(occurredAtMillis = :oldestOccurredAtMillis AND id >= :oldestId)) " +
            "ORDER BY occurredAtMillis DESC, id DESC LIMIT :limit"
    )
    fun observeAllEventsByTypesThrough(
        ownerUserId: String,
        types: List<String>,
        oldestOccurredAtMillis: Long,
        oldestId: Long,
        limit: Int,
    ): Flow<List<FriendActivityEventEntity>>

    @Query(
        "SELECT worldName FROM friend_activity_events " +
            "WHERE ownerUserId = :ownerUserId AND worldId = :worldId AND worldName IS NOT NULL " +
            "ORDER BY id DESC LIMIT 1"
    )
    suspend fun cachedEventWorldName(ownerUserId: String, worldId: String): String?

    @Query(
        "SELECT worldName FROM friend_activity_sessions " +
            "WHERE ownerUserId = :ownerUserId AND worldId = :worldId AND worldName IS NOT NULL " +
            "ORDER BY id DESC LIMIT 1"
    )
    suspend fun cachedSessionWorldName(ownerUserId: String, worldId: String): String?

    @Query(
        "UPDATE friend_activity_events SET worldName = :worldName " +
            "WHERE ownerUserId = :ownerUserId AND worldId = :worldId"
    )
    suspend fun updateEventWorldNames(ownerUserId: String, worldId: String, worldName: String)

    @Query(
        "UPDATE friend_activity_sessions SET worldName = :worldName " +
            "WHERE ownerUserId = :ownerUserId AND worldId = :worldId"
    )
    suspend fun updateSessionWorldNames(ownerUserId: String, worldId: String, worldName: String)

    @Insert
    suspend fun insertSession(session: FriendActivitySessionEntity): Long

    @Query(
        "SELECT * FROM friend_activity_sessions " +
            "WHERE ownerUserId = :ownerUserId AND friendUserId = :friendUserId AND endedAtMillis IS NULL " +
            "ORDER BY id DESC LIMIT 1"
    )
    suspend fun openSession(ownerUserId: String, friendUserId: String): FriendActivitySessionEntity?

    @Query(
        "SELECT * FROM friend_activity_sessions " +
            "WHERE ownerUserId = :ownerUserId AND endedAtMillis IS NULL"
    )
    suspend fun incompleteSessions(ownerUserId: String): List<FriendActivitySessionEntity>

    @Query(
        "UPDATE friend_activity_sessions SET endedAtMillis = :endedAtMillis, durationMillis = :durationMillis " +
            "WHERE id = :sessionId"
    )
    suspend fun completeSession(sessionId: Long, endedAtMillis: Long, durationMillis: Long)

    @Query("UPDATE friend_activity_sessions SET durationMillis = :durationMillis WHERE id = :sessionId")
    suspend fun checkpointSession(sessionId: Long, durationMillis: Long)

    @Query(
        "SELECT * FROM friend_activity_sessions " +
            "WHERE ownerUserId = :ownerUserId AND friendUserId = :friendUserId " +
            "ORDER BY startedAtMillis DESC, id DESC"
    )
    suspend fun sessions(ownerUserId: String, friendUserId: String): List<FriendActivitySessionEntity>

    /** 进程中断后只结算到最后的检查点，不把未监测的间隔算入相遇时长。 */
    @Transaction
    suspend fun finalizeIncompleteSessions(ownerUserId: String) {
        val summariesByUserId = summaries(ownerUserId)
            .associateByTo(mutableMapOf(), FriendActivitySummaryEntity::friendUserId)
        incompleteSessions(ownerUserId).forEach { session ->
            completeSession(session.id, session.startedAtMillis + session.durationMillis, session.durationMillis)
            if (session.durationMillis <= 0L) return@forEach
            val summary = summariesByUserId[session.friendUserId] ?: return@forEach
            summariesByUserId[session.friendUserId] = summary.copy(
                lastSeenTogetherAtMillis = latest(
                    summary.lastSeenTogetherAtMillis,
                    session.startedAtMillis + session.durationMillis,
                ),
            )
        }
        if (summariesByUserId.isNotEmpty()) upsertSummaries(summariesByUserId.values.toList())
    }

    @Query("DELETE FROM friend_activity_events WHERE ownerUserId = :ownerUserId")
    suspend fun deleteEvents(ownerUserId: String)

    @Query("DELETE FROM friend_activity_sessions WHERE ownerUserId = :ownerUserId")
    suspend fun deleteSessions(ownerUserId: String)

    @Query("DELETE FROM friend_activity_summaries WHERE ownerUserId = :ownerUserId")
    suspend fun deleteSummaries(ownerUserId: String)

    @Query("DELETE FROM friend_activity_events")
    suspend fun deleteAllEvents()

    @Query("DELETE FROM friend_activity_sessions")
    suspend fun deleteAllSessions()

    @Query("DELETE FROM friend_activity_summaries")
    suspend fun deleteAllSummaries()

    @Query("SELECT * FROM friend_activity_events WHERE ownerUserId = :ownerUserId ORDER BY occurredAtMillis, id")
    suspend fun exportEvents(ownerUserId: String): List<FriendActivityEventEntity>

    @Query("SELECT * FROM friend_activity_sessions WHERE ownerUserId = :ownerUserId ORDER BY startedAtMillis, id")
    suspend fun exportSessions(ownerUserId: String): List<FriendActivitySessionEntity>

    @Query("SELECT * FROM imported_statistics_rows WHERE ownerUserId = :ownerUserId")
    suspend fun importedStatisticsRows(ownerUserId: String): List<ImportedStatisticsRowEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertImportedStatisticsRows(rows: List<ImportedStatisticsRowEntity>)

    @Upsert
    suspend fun upsertSessions(sessions: List<FriendActivitySessionEntity>)

    @Query("DELETE FROM imported_statistics_rows WHERE ownerUserId = :ownerUserId")
    suspend fun deleteImportedStatisticsRows(ownerUserId: String)

    @Query("DELETE FROM imported_statistics_rows")
    suspend fun deleteAllImportedStatisticsRows()

    @Transaction
    suspend fun statisticsSnapshot(ownerUserId: String): StatisticsSnapshot = StatisticsSnapshot(
        ownerUserId, summaries(ownerUserId), exportEvents(ownerUserId), exportSessions(ownerUserId),
        importedStatisticsRows(ownerUserId),
    )

    /** 与实时监测共用写入代次和事务，避免删除账户后慢速导入使数据复活。 */
    @Transaction
    suspend fun mergeStatistics(token: FriendActivityWriteToken, incoming: StatisticsSnapshot): Boolean {
        if (generation(token.ownerUserId) != token.generation) return false
        require(incoming.ownerUserId == token.ownerUserId)
        val local = statisticsSnapshot(token.ownerUserId)
        val sessions = mergeStatisticsSessions(local.sessions, incoming.sessions, preserveLocalOpenSessions = true)
        upsertSessions(sessions)
        upsertSummaries(mergeStatisticsSummaries(local, incoming, sessions))
        val knownEvents = local.events.mapTo(mutableSetOf()) { it.statisticsKey() }
        insertEvents(incoming.events.filter { knownEvents.add(it.statisticsKey()) }.map { it.copy(id = 0L) })
        insertImportedStatisticsRows(incoming.importedRows)
        return true
    }

    @Transaction
    suspend fun activateAccount(ownerUserId: String): FriendActivityWriteToken {
        insertGeneration(FriendActivityGenerationEntity(ownerUserId, generation = 0L))
        return FriendActivityWriteToken(ownerUserId, checkNotNull(generation(ownerUserId)))
    }

    @Transaction
    suspend fun clearAccount(ownerUserId: String) {
        insertGeneration(FriendActivityGenerationEntity(ownerUserId, generation = 0L))
        incrementGeneration(ownerUserId)
        resetFriendBaseline(ownerUserId)
        deleteEvents(ownerUserId)
        deleteSessions(ownerUserId)
        deleteSummaries(ownerUserId)
        deleteImportedStatisticsRows(ownerUserId)
    }

    @Transaction
    suspend fun clearAll() {
        incrementAllGenerations()
        resetAllFriendBaselines()
        deleteAllEvents()
        deleteAllSessions()
        deleteAllSummaries()
        deleteAllImportedStatisticsRows()
    }

    @Transaction
    suspend fun cachedWorldName(ownerUserId: String, worldId: String): String? =
        cachedEventWorldName(ownerUserId, worldId)
            ?: cachedSessionWorldName(ownerUserId, worldId)

    @Transaction
    suspend fun cacheWorldName(ownerUserId: String, worldId: String, worldName: String) {
        updateEventWorldNames(ownerUserId, worldId, worldName)
        updateSessionWorldNames(ownerUserId, worldId, worldName)
    }

    @Transaction
    suspend fun record(
        token: FriendActivityWriteToken,
        observations: Collection<FriendActivityObservation>,
        batch: FriendActivityBatch,
        nowMillis: Long,
        reconcileFriendList: Boolean = false,
        reconcileOfflineObservations: Boolean = false,
        /** false 表示非完整权威快照（仅活跃时间/socket 局部更新），不能覆盖离线对账基线。 */
        authoritativeObservations: Boolean = true,
    ): Boolean {
        if (generation(token.ownerUserId) != token.generation) return false

        val summariesByUserId = summaries(token.ownerUserId)
            .associateByTo(mutableMapOf(), FriendActivitySummaryEntity::friendUserId)
        val offlineEvents = mutableListOf<FriendActivityEventEntity>()
        if (reconcileOfflineObservations) {
            observations.forEach { observation ->
                val previous = summariesByUserId[observation.userId] ?: return@forEach
                // 从未保存过快照的旧数据只静默建立基线，避免升级后第一次登录刷屏。
                if (!previous.isCurrentFriend || previous.observedAtMillis == null) return@forEach
                offlineEvents += observation.offlineReconciliationEvents(
                    ownerUserId = token.ownerUserId,
                    previous = previous,
                    occurredAtMillis = nowMillis,
                )
            }
        }
        offlineEvents.forEach { event ->
            val current = summariesByUserId[event.friendUserId] ?: return@forEach
            val updated = when (event.type) {
                FriendActivityEventType.Online.name -> current.copy(
                    lastOnlineAtMillis = latest(current.lastOnlineAtMillis, event.occurredAtMillis),
                )
                FriendActivityEventType.Offline.name -> current.copy(
                    lastOfflineAtMillis = latest(current.lastOfflineAtMillis, event.occurredAtMillis),
                )
                else -> current
            }
            summariesByUserId[event.friendUserId] = updated
        }
        observations.forEach { observation ->
            val current = summariesByUserId[observation.userId]
            if (!authoritativeObservations && current != null) {
                // 登录首轮刷新会先发一条只带活跃时间的非权威快照；若此时覆盖 observed*，
                // 紧接着的完整列表对账会误以为没有离线变化。
                summariesByUserId[observation.userId] = current.copy(
                    lastActivityAtMillis = latest(current.lastActivityAtMillis, observation.lastActivityAtMillis),
                )
                return@forEach
            }
            val base = current ?: FriendActivitySummaryEntity(
                ownerUserId = token.ownerUserId,
                friendUserId = observation.userId,
                displayName = observation.displayName,
                profileImageUrl = observation.profileImageUrl,
            )
            val updated = base.copy(
                displayName = observation.displayName.ifBlank { base.displayName },
                profileImageUrl = observation.profileImageUrl.ifBlank { base.profileImageUrl },
                lastActivityAtMillis = latest(
                    current?.lastActivityAtMillis,
                    observation.lastActivityAtMillis,
                ),
            )
            summariesByUserId[observation.userId] = if (authoritativeObservations) {
                updated.copy(
                    observedLocation = observation.location,
                    observedStatus = observation.status,
                    observedStatusDescription = observation.statusDescription,
                    observedBio = observation.bio,
                    observedAvatarImageUrl = observation.avatarImageUrl,
                    observedTravelingToLocation = observation.travelingToLocation,
                    observedAtMillis = nowMillis,
                )
            } else {
                updated
            }
        }

        // 完整好友列表对账：首次只建立基线，之后多出来的是加好友、少掉的是解除好友。
        val reconciliation = mutableListOf<FriendActivityEventEntity>()
        if (reconcileFriendList) {
            val baselineEstablishedAt = generationRow(token.ownerUserId)?.friendBaselineEstablishedAtMillis
            val currentFriendIds = observations.mapTo(mutableSetOf(), FriendActivityObservation::userId)
            if (baselineEstablishedAt == null) {
                currentFriendIds.forEach { userId ->
                    summariesByUserId[userId]?.let { summary ->
                        summariesByUserId[userId] = summary.copy(isCurrentFriend = true)
                    }
                }
                establishFriendBaseline(token.ownerUserId, nowMillis)
            } else {
                val previousFriendIds = summariesByUserId.values
                    .filter(FriendActivitySummaryEntity::isCurrentFriend)
                    .mapTo(mutableSetOf(), FriendActivitySummaryEntity::friendUserId)
                (currentFriendIds - previousFriendIds).forEach { userId ->
                    val summary = summariesByUserId.getValue(userId)
                    summariesByUserId[userId] = summary.copy(isCurrentFriend = true, addedAtMillis = nowMillis)
                    reconciliation += summary.toFriendRelationEvent(
                        ownerUserId = token.ownerUserId,
                        type = FriendActivityEventType.FriendAdded,
                        occurredAtMillis = nowMillis,
                        offlineReconciled = reconcileOfflineObservations,
                    )
                }
                (previousFriendIds - currentFriendIds).forEach { userId ->
                    val summary = summariesByUserId[userId] ?: return@forEach
                    summariesByUserId[userId] = summary.copy(isCurrentFriend = false)
                    reconciliation += summary.toFriendRelationEvent(
                        ownerUserId = token.ownerUserId,
                        type = FriendActivityEventType.FriendRemoved,
                        occurredAtMillis = nowMillis,
                        offlineReconciled = reconcileOfflineObservations,
                    )
                }
            }
        }

        val storedEvents = offlineEvents.toMutableList()
        batch.events.forEach { event ->
            val current = summariesByUserId[event.userId] ?: event.toInitialSummary(token.ownerUserId)
            var updated = current.copy(
                lastOnlineAtMillis = if (event.type == FriendActivityEventType.Online) {
                    event.occurredAtMillis
                } else current.lastOnlineAtMillis,
                lastOfflineAtMillis = if (event.type == FriendActivityEventType.Offline) {
                    event.occurredAtMillis
                } else current.lastOfflineAtMillis,
            )
            if (event.type == FriendActivityEventType.AvatarChanged && !event.currentValue.isNullOrBlank()) {
                updated = updated.copy(observedAvatarImageUrl = event.currentValue)
            }
            summariesByUserId[event.userId] = updated
            storedEvents += event.toEntity(token.ownerUserId)
        }
        storedEvents += reconciliation

        batch.meetings.forEach { meeting ->
            val observation = observations.firstOrNull { it.userId == meeting.userId }
            val current = summariesByUserId[meeting.userId] ?: FriendActivitySummaryEntity(
                ownerUserId = token.ownerUserId,
                friendUserId = meeting.userId,
                displayName = observation?.displayName.orEmpty(),
                profileImageUrl = observation?.profileImageUrl.orEmpty(),
            )
            when (meeting) {
                is FriendMeetingChange.Started -> {
                    insertSession(
                        FriendActivitySessionEntity(
                            ownerUserId = token.ownerUserId,
                            friendUserId = meeting.userId,
                            displayName = observation?.displayName ?: current.displayName,
                            profileImageUrl = observation?.profileImageUrl ?: current.profileImageUrl,
                            startedAtMillis = meeting.occurredAtMillis,
                            worldId = meeting.worldId,
                            accessType = meeting.accessType.name,
                            announced = meeting.announce,
                            location = meeting.location,
                        )
                    )
                    summariesByUserId[meeting.userId] = current.copy(
                        meetingCount = current.meetingCount + if (meeting.announce) 1 else 0,
                    )
                    if (meeting.announce) {
                        storedEvents += meeting.toEvent(
                            summary = current,
                            type = FriendActivityEventType.Met,
                            worldId = meeting.worldId,
                            accessType = meeting.accessType.name,
                        )
                    }
                }
                is FriendMeetingChange.Ended -> {
                    val session = openSession(token.ownerUserId, meeting.userId) ?: return@forEach
                    val duration = maxOf(session.durationMillis, meeting.durationMillis)
                    val additionalDuration = duration - session.durationMillis
                    completeSession(session.id, meeting.occurredAtMillis, duration)
                    summariesByUserId[meeting.userId] = current.copy(
                        lastSeenTogetherAtMillis = meeting.occurredAtMillis,
                        togetherDurationMillis = current.togetherDurationMillis + additionalDuration,
                    )
                    if (session.announced) {
                        storedEvents += meeting.toEvent(
                            summary = current,
                            type = FriendActivityEventType.Left,
                            worldId = session.worldId,
                            accessType = session.accessType,
                        )
                    }
                }
                is FriendMeetingChange.Checkpoint -> {
                    val session = openSession(token.ownerUserId, meeting.userId) ?: return@forEach
                    val duration = maxOf(session.durationMillis, meeting.durationMillis)
                    val additionalDuration = duration - session.durationMillis
                    checkpointSession(session.id, duration)
                    summariesByUserId[meeting.userId] = current.copy(
                        togetherDurationMillis = current.togetherDurationMillis + additionalDuration,
                    )
                }
            }
        }

        if (summariesByUserId.isNotEmpty()) upsertSummaries(summariesByUserId.values.toList())
        if (storedEvents.isNotEmpty()) insertEvents(storedEvents)

        // 动态和相遇明细是可迁移的统计数据，不能随时间线展示上限过期删除。
        return true
    }
}

private fun latest(first: Long?, second: Long?): Long? = when {
    first == null -> second
    second == null -> first
    else -> maxOf(first, second)
}

private fun FriendActivityObservation.offlineReconciliationEvents(
    ownerUserId: String,
    previous: FriendActivitySummaryEntity,
    occurredAtMillis: Long,
): List<FriendActivityEventEntity> = buildList {
    val eventDisplayName = displayName.ifBlank { previous.displayName }
    val eventProfileImageUrl = profileImageUrl.ifBlank { previous.profileImageUrl }
    fun event(
        type: FriendActivityEventType,
        previousValue: String? = null,
        currentValue: String? = null,
        worldId: String? = null,
        accessType: FriendActivityAccessType? = null,
        location: String = "",
    ) = FriendActivityEventEntity(
        ownerUserId = ownerUserId,
        friendUserId = userId,
        displayName = eventDisplayName,
        profileImageUrl = eventProfileImageUrl,
        type = type.name,
        occurredAtMillis = occurredAtMillis,
        previousValue = previousValue,
        currentValue = currentValue,
        worldId = worldId,
        worldName = null,
        accessType = accessType?.name,
        location = location,
        offlineReconciled = true,
    )

    val previousInstance = friendActivityInstanceKey(
        previous.observedLocation,
        previous.observedTravelingToLocation,
    )
    val currentInstance = activityInstanceKey()
    val previousStatus = friendActivityStatusValue(
        previous.observedStatus,
        previous.observedStatusDescription,
    )
    val currentStatus = statusValue()

    when {
        previousInstance == null && currentInstance != null -> add(
            event(
                type = FriendActivityEventType.Online,
                currentValue = currentStatus,
                worldId = currentInstance.substringBefore(':'),
                accessType = currentInstance.accessType(),
                location = currentInstance,
            )
        )
        previousInstance != null && currentInstance == null -> add(
            event(
                type = FriendActivityEventType.Offline,
                worldId = previousInstance.substringBefore(':'),
                accessType = previousInstance.accessType(),
                location = previousInstance,
            )
        )
        previousInstance != null && currentInstance != null && previousInstance != currentInstance -> add(
            event(
                type = FriendActivityEventType.LocationChanged,
                previousValue = previousInstance,
                currentValue = currentStatus,
                worldId = currentInstance.substringBefore(':'),
                accessType = currentInstance.accessType(),
                location = currentInstance,
            )
        )
    }
    if (previousInstance != null && currentInstance != null &&
        previousInstance == currentInstance && previousStatus != currentStatus) {
        add(
            event(
                type = FriendActivityEventType.StatusChanged,
                previousValue = previousStatus,
                currentValue = currentStatus,
            )
        )
    }
    if (previous.displayName.isNotBlank() && displayName.isNotBlank() &&
        previous.displayName != displayName) {
        add(
            event(
                type = FriendActivityEventType.DisplayNameChanged,
                previousValue = previous.displayName,
                currentValue = displayName,
            )
        )
    }
    if (previous.observedBio != bio) {
        add(
            event(
                type = FriendActivityEventType.BioChanged,
                previousValue = previous.observedBio,
                currentValue = bio,
            )
        )
    }
    if (previous.observedAvatarImageUrl.isNotBlank() && avatarImageUrl.isNotBlank() &&
        previous.observedAvatarImageUrl != avatarImageUrl) {
        add(
            event(
                type = FriendActivityEventType.AvatarChanged,
                previousValue = previous.observedAvatarImageUrl,
                currentValue = avatarImageUrl,
            )
        )
    }
}

private fun FriendActivityEventDraft.toInitialSummary(ownerUserId: String) =
    FriendActivitySummaryEntity(
        ownerUserId = ownerUserId,
        friendUserId = userId,
        displayName = displayName,
        profileImageUrl = profileImageUrl,
    )

private fun FriendActivityEventDraft.toEntity(ownerUserId: String) = FriendActivityEventEntity(
    ownerUserId = ownerUserId,
    friendUserId = userId,
    displayName = displayName,
    profileImageUrl = profileImageUrl,
    type = type.name,
    occurredAtMillis = occurredAtMillis,
    previousValue = previousValue,
    currentValue = currentValue,
    worldId = worldId,
    worldName = null,
    accessType = accessType?.name,
    location = location,
)

private fun FriendActivitySummaryEntity.toFriendRelationEvent(
    ownerUserId: String,
    type: FriendActivityEventType,
    occurredAtMillis: Long,
    offlineReconciled: Boolean = false,
) = FriendActivityEventEntity(
    ownerUserId = ownerUserId,
    friendUserId = friendUserId,
    displayName = displayName,
    profileImageUrl = profileImageUrl,
    type = type.name,
    occurredAtMillis = occurredAtMillis,
    offlineReconciled = offlineReconciled,
)

private fun FriendMeetingChange.toEvent(
    summary: FriendActivitySummaryEntity,
    type: FriendActivityEventType,
    worldId: String,
    accessType: String,
) = FriendActivityEventEntity(
    ownerUserId = summary.ownerUserId,
    friendUserId = userId,
    displayName = summary.displayName,
    profileImageUrl = summary.profileImageUrl,
    type = type.name,
    occurredAtMillis = occurredAtMillis,
    worldId = worldId,
    accessType = accessType,
)
