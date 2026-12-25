package presentation.screens.activity

import com.vrcn.app.presentation.screens.activity.offlineActivityGroups
import com.vrcn.app.service.FriendActivityEvent
import com.vrcn.app.service.FriendActivityEventType
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class FriendActivityOfflineGroupingTest {
    private fun event(
        id: Long,
        friendId: String = "usr_friend",
        type: FriendActivityEventType = FriendActivityEventType.DisplayNameChanged,
        occurredAt: Long = 5_000L,
        offline: Boolean = true,
    ) = FriendActivityEvent(
        id = id,
        friendUserId = friendId,
        displayName = "Friend",
        profileImageUrl = "",
        type = type,
        occurredAtMillis = occurredAt,
        previousValue = null,
        currentValue = null,
        worldId = null,
        worldName = null,
        accessType = null,
        offlineReconciled = offline,
    )

    @Test
    fun groupsMultipleOfflineChangesFromSameSync() {
        val events = listOf(
            event(1, type = FriendActivityEventType.DisplayNameChanged),
            event(2, type = FriendActivityEventType.LocationChanged),
            event(3, type = FriendActivityEventType.AvatarChanged),
        )
        val groups = events.offlineActivityGroups()
        assertEquals(1, groups.size)
        assertEquals(listOf(1L, 2L, 3L), groups.values.single().map { it.id })
    }

    @Test
    fun keepsDifferentFriendsTimestampsAndSingleEventsUngrouped() {
        val events = listOf(
            event(1, friendId = "usr_a", occurredAt = 5_000L),
            event(2, friendId = "usr_a", occurredAt = 6_000L),
            event(3, friendId = "usr_b", occurredAt = 5_000L),
            event(4, friendId = "usr_c", occurredAt = 5_000L, offline = true),
            event(5, friendId = "usr_d", type = FriendActivityEventType.Online, occurredAt = 7_000L, offline = false),
        )
        assertTrue(events.offlineActivityGroups().isEmpty())
    }
}