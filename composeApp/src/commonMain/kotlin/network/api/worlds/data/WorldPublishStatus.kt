package com.vrcn.app.network.api.worlds.data

import kotlinx.serialization.Serializable

@Serializable
data class WorldPublishStatus(
    val canPublish: Boolean,
)
