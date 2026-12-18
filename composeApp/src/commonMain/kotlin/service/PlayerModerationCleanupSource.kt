package com.vrcn.app.service

import com.vrcn.app.core.shared.AccountSessionToken
import com.vrcn.app.network.api.playermoderation.PlayerModerationApi
import com.vrcn.app.network.api.playermoderation.data.PlayerModerationData
import com.vrcn.app.network.api.playermoderation.data.PlayerModerationType

data class PlayerModerationCleanupResponse<T>(
    val result: Result<T>,
    val sessionToken: AccountSessionToken,
)

interface PlayerModerationCleanupSource {
    suspend fun getAll(
        sessionToken: AccountSessionToken,
    ): PlayerModerationCleanupResponse<List<PlayerModerationData>>?

    suspend fun get(
        sessionToken: AccountSessionToken,
        type: PlayerModerationType,
    ): PlayerModerationCleanupResponse<List<PlayerModerationData>>?

    suspend fun remove(
        sessionToken: AccountSessionToken,
        targetUserId: String,
        type: PlayerModerationType,
    ): PlayerModerationCleanupResponse<Unit>?
}

class AuthenticatedPlayerModerationCleanupSource(
    private val api: PlayerModerationApi,
    private val authService: AuthService,
) : PlayerModerationCleanupSource {
    override suspend fun getAll(
        sessionToken: AccountSessionToken,
    ): PlayerModerationCleanupResponse<List<PlayerModerationData>>? =
        authService.runSessionBoundCatching(sessionToken) { api.get() }?.let {
            PlayerModerationCleanupResponse(it.result, it.sessionToken)
        }

    override suspend fun get(
        sessionToken: AccountSessionToken,
        type: PlayerModerationType,
    ): PlayerModerationCleanupResponse<List<PlayerModerationData>>? =
        authService.runSessionBoundCatching(sessionToken) { api.get(type) }?.let {
            PlayerModerationCleanupResponse(it.result, it.sessionToken)
        }

    override suspend fun remove(
        sessionToken: AccountSessionToken,
        targetUserId: String,
        type: PlayerModerationType,
    ): PlayerModerationCleanupResponse<Unit>? =
        authService.runSessionBoundCatching(sessionToken) { api.remove(targetUserId, type) }?.let {
            PlayerModerationCleanupResponse(it.result, it.sessionToken)
        }
}
