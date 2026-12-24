package com.vrcn.app.network.websocket.data.content

import com.vrcn.app.network.api.attributes.LocationType
import com.vrcn.app.network.api.friends.date.FriendData
import kotlinx.serialization.Serializable

@Serializable
data class FriendActiveContent(
    override val user: UserContent,
    override val userId: String
): FriendEventsContent(){
    internal fun toFriendData(existing: FriendData?) = user.toFriendData(
        userId = userId,
        location = LocationType.Offline.value,
        existing = existing,
    )
}
