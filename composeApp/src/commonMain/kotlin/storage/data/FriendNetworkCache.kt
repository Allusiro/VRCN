package com.vrcn.app.storage.data

import com.vrcn.app.network.api.users.data.MutualFriendData
import kotlinx.serialization.Serializable

@Serializable
data class FriendNetworkCache(
    val userId: String,
    val updatedAt: Long,
    val nodes: List<MutualFriendData>,
    val edges: Map<String, List<String>>,
)
