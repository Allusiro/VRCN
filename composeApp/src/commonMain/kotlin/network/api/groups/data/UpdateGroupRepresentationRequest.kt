package com.vrcn.app.network.api.groups.data

import kotlinx.serialization.Serializable

@Serializable
data class UpdateGroupRepresentationRequest(
    val isRepresenting: Boolean,
)
