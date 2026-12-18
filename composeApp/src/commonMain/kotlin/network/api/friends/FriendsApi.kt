package com.vrcn.app.network.api.friends

import com.vrcn.app.core.extensions.fetchDataList
import com.vrcn.app.network.api.attributes.AUTH_API_PREFIX
import com.vrcn.app.network.api.attributes.FRIENDS_API_PREFIX
import com.vrcn.app.network.api.attributes.USER_API_PREFIX
import com.vrcn.app.network.api.attributes.VRChatResponse
import com.vrcn.app.network.api.attributes.LocationType
import com.vrcn.app.network.api.attributes.UserStatus
import com.vrcn.app.network.api.friends.date.FriendData
import com.vrcn.app.network.api.notification.data.NotificationDataV2
import com.vrcn.app.network.extensions.checkSuccess
import io.ktor.client.*
import io.ktor.client.request.*
import io.ktor.http.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.FlowCollector
import kotlinx.coroutines.flow.flow

class FriendsApi(private val client: HttpClient) {
    /**
     * 获取特定所有好友信息
     */
    fun friendsFlow(
        offline: Boolean = false,
        offset: Int = 0,
        n: Int = 50,
    ): Flow<List<FriendData>> =
        flow {
            fetchFriendList(
                offline = offline,
                offset = offset,
                n = n
            )
        }

    /**
     * 获取所有好友信息
     */
    fun allFriendsFlow(): Flow<List<FriendData>> =
        flow {
            fetchFriendList(offline = false)
            fetchFriendList(offline = true)
        }

    /**
     * 获取好友信息
     */
    private suspend fun FlowCollector<List<FriendData>>.fetchFriendList(
        offline: Boolean = false,
        offset: Int = 0,
        n: Int = 50,
    ) {
        fetchDataList(offset, n) { currentOffset, _ ->
            client.get {
                url { path(AUTH_API_PREFIX, USER_API_PREFIX, FRIENDS_API_PREFIX) }
                parameter("offline", offline.toString())
                parameter("offset", currentOffset.toString())
                parameter("n", n.toString())
            }.checkSuccess<List<FriendData>>().map { friend ->
                if (offline) {
                    friend.copy(
                        location = LocationType.Offline.value,
                        status = UserStatus.Offline,
                        travelingToLocation = "",
                    )
                } else {
                    friend
                }
            }
        }
    }

    suspend fun sendFriendRequest(userId: String) = client.post {
        url { path(USER_API_PREFIX, userId, "friendRequest") }
    }.checkSuccess<NotificationDataV2>()

    suspend fun deleteFriendRequest(userId: String) = client.delete {
        url { path(USER_API_PREFIX, userId, "friendRequest") }
    }.checkSuccess<VRChatResponse>()

    suspend fun unfriend(userId: String) = client.delete {
        url { path(AUTH_API_PREFIX, USER_API_PREFIX, FRIENDS_API_PREFIX, userId) }
    }.checkSuccess<VRChatResponse>()

}
