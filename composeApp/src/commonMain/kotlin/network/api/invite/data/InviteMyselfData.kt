package com.vrcn.app.network.api.invite.data

import com.vrcn.app.network.api.attributes.NotificationType
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class InviteMyselfData(
    @SerialName("created_at")
    val createdAt: String,
    val details: Details,
    val id: String,
    val message: String,
    val senderUserId: String,
    val senderUsername: String,
    val receiverUserId: String?,
    val type: NotificationType,
) {

    @Serializable
    data class Details(
        val worldId: String,
        val worldName: String,
    )

}