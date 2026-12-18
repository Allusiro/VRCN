package com.vrcn.app.network.api.feedback

import com.vrcn.app.network.api.attributes.CONFIG_API_PREFIX
import com.vrcn.app.network.api.attributes.MODERATION_REPORTS_API_PREFIX
import com.vrcn.app.network.api.feedback.data.ModerationReportRequest
import com.vrcn.app.network.api.feedback.data.ReportConfigData
import com.vrcn.app.network.extensions.checkSuccess
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType

class FeedbackApi(private val client: HttpClient) {
    /** 举报可选的类型、分类与原因，来自 VRChat 的公开配置。 */
    suspend fun reportConfig(): ReportConfigData =
        client.get(CONFIG_API_PREFIX).checkSuccess()

    /** 提交举报，由 VRChat 审核团队处理。 */
    suspend fun submitReport(request: ModerationReportRequest) {
        client.post(MODERATION_REPORTS_API_PREFIX) {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.checkSuccess { Unit }
    }
}
