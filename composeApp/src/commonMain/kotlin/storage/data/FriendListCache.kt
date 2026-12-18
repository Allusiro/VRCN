package com.vrcn.app.storage.data

import com.vrcn.app.network.api.friends.date.FriendData
import kotlinx.serialization.Serializable

@Serializable
data class FriendListCache(
    val friends: List<FriendData>,
)
