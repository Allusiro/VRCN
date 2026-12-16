package com.vrcn.app.presentation.screens.user

import com.vrcn.app.core.shared.AccountSessionToken
import com.vrcn.app.network.api.playermoderation.data.PlayerModerationData
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class ProfilePlayerModerationCacheTest {
    @Test
    fun profileControlsShareAReadUntilItsSessionOrRemoteStateChanges() = runTest {
        var reads = 0
        val moderation = PlayerModerationData(
            targetUserId = TARGET_USER_ID,
            type = "block",
        )
        val cache = ProfilePlayerModerationCache { _, _ ->
            reads++
            listOf(moderation)
        }
        val firstSession = AccountSessionToken("usr_owner", generation = 1)

        repeat(4) {
            assertEquals(listOf(moderation), cache.get(firstSession, TARGET_USER_ID))
        }
        assertEquals(1, reads)

        cache.invalidate(firstSession, TARGET_USER_ID)
        cache.get(firstSession, TARGET_USER_ID)
        assertEquals(2, reads)

        cache.get(AccountSessionToken("usr_owner", generation = 2), TARGET_USER_ID)
        assertEquals(3, reads)
    }

    private companion object {
        const val TARGET_USER_ID = "usr_target"
    }
}
