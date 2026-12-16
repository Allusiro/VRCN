package com.vrcn.app.network.api.invite.data

import kotlinx.serialization.Serializable

@Serializable
data class InviteResponseRequest(
    val responseSlot: Int,
)
