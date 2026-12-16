package com.vrcn.app.network.api.groups.data

import kotlinx.serialization.Serializable

@Serializable
data class UpdateGroupMemberNotificationsRequest(
    val isSubscribedToAnnouncements: Boolean,
)
