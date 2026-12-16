package com.vrcn.app.network.api.groups.data

import kotlinx.serialization.Serializable

@Serializable
data class JoinGroupRequest(
    val inviteId: String? = null,
)
