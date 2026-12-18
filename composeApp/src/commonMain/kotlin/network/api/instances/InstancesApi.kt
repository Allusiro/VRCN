package com.vrcn.app.network.api.instances


import com.vrcn.app.network.api.attributes.INSTANCES_API_SUFFIX
import com.vrcn.app.network.api.instances.data.InstanceCreationOptions
import com.vrcn.app.network.api.instances.data.InstanceCloseResponse
import com.vrcn.app.network.api.instances.data.InstanceData
import com.vrcn.app.network.api.instances.data.toCreateInstanceRequest
import com.vrcn.app.network.extensions.checkSuccess
import io.ktor.client.*
import io.ktor.client.request.*
import io.ktor.http.*


class InstancesApi(private val client: HttpClient) {
    /**
     * 通过位置获取单个实例信息
     */
    suspend fun instanceByLocation(location: String): InstanceData {
        return client.get { url { path(INSTANCES_API_SUFFIX, location) } }
            .checkSuccess()
    }

    /** 获取关闭流程使用的实例快照，保留协议中可选字段的缺失状态。 */
    suspend fun closeStatus(worldId: String, instanceId: String): InstanceCloseResponse {
        val location = "$worldId:$instanceId"
        return client.get { url { path(INSTANCES_API_SUFFIX, location) } }
            .checkSuccess()
    }

    /**
     * 立即关闭实例。
     */
    suspend fun closeInstance(worldId: String, instanceId: String): InstanceCloseResponse {
        val location = "$worldId:$instanceId"
        return client.delete { url { path(INSTANCES_API_SUFFIX, location) } }
            .checkSuccess()
    }

    suspend fun createInstance(options: InstanceCreationOptions): InstanceData {
        return client.post(INSTANCES_API_SUFFIX) {
            contentType(ContentType.Application.Json)
            setBody(options.toCreateInstanceRequest())
        }.checkSuccess()
    }
}
