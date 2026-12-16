package com.vrcn.app.network.api.groups.data

import com.vrcn.app.network.api.instances.data.InstanceData
import kotlinx.serialization.Serializable

@Serializable
data class GroupInstancesResponse(
    val instances: List<InstanceData> = emptyList(),
)
