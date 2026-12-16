package com.vrcn.app.network.api.notification

import com.vrcn.app.network.api.attributes.*
import com.vrcn.app.network.api.notification.data.NotificationData
import com.vrcn.app.network.api.notification.data.NotificationDataV2
import com.vrcn.app.network.api.notification.data.RespondNotificationRequest
import com.vrcn.app.network.extensions.checkSuccess
import com.vrcn.app.presentation.screens.home.data.NotificationItemData
import io.ktor.client.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*

class NotificationApi(
    private val client: HttpClient,
) {

    suspend fun fetchNotifications(limit: Int = 100): List<NotificationData> =
        client.get(NOTIFICATIONS_API_PREFIX) {
            parameter("limit", limit)
        }.checkSuccess()


    suspend fun responseNotification(id: String, response: NotificationItemData.ActionData): String =
        client.post("$NOTIFICATIONS_API_PREFIX/$id/respond") {
            contentType(ContentType.Application.Json)
            setBody(
                RespondNotificationRequest(
                    responseData = response.data,
                    responseType = response.type,
                ),
            )
        }.checkSuccess { bodyAsText() }


    suspend fun fetchNotificationsV2(
        type: String = NotificationType.All.value,
        // the only type you can see hidden content on is friendRequest
        hidden: Boolean = false,
        n: Int = 100,
        offset: Int = 0,
    ): List<NotificationDataV2> =
        client.get {
            url { path(AUTH_API_PREFIX, USER_API_PREFIX, NOTIFICATIONS_API_PREFIX) }
            parameter("type", type)
            parameter("hidden", hidden)
            parameter("n", n)
            parameter("offset", offset)
        }.checkSuccess()



    suspend fun acceptFriendRequest(notificationId: String): VRChatResponse =
        client.put {
            url {
                path(
                    AUTH_API_PREFIX,
                    USER_API_PREFIX,
                    NOTIFICATIONS_API_PREFIX,
                    notificationId,
                    "accept"
                )
            }
        }.checkSuccess()



    /** Marks a current Pipeline `/notifications` item as seen. */
    suspend fun markPipelineNotificationAsRead(notificationId: String) {
        client.post {
            url { path(NOTIFICATIONS_API_PREFIX, notificationId, "see") }
        }.checkSuccess<Unit>()
    }

    /** Marks a legacy `/auth/user/notifications` item as seen. */
    suspend fun markLegacyNotificationAsRead(notificationId: String): VRChatResponse =
        client.put {
            url {
                path(
                    AUTH_API_PREFIX,
                    USER_API_PREFIX,
                    NOTIFICATIONS_API_PREFIX,
                    notificationId,
                    "see"
                )
            }
        }.checkSuccess()

    /** Deletes a notification returned by the current `/notifications` API. */
    suspend fun deleteNotificationV2(notificationId: String) {
        client.delete {
            url { path(NOTIFICATIONS_API_PREFIX, notificationId) }
        }.checkSuccess<Unit>()
    }

    /** Hides a notification returned by the legacy `/auth/user/notifications` API. */
    suspend fun deleteNotification(notificationId: String): VRChatResponse =
        client.put {
            url {
                path(
                    AUTH_API_PREFIX,
                    USER_API_PREFIX,
                    NOTIFICATIONS_API_PREFIX,
                    notificationId,
                    "hide"
                )
            }
        }.checkSuccess()


    suspend fun clearAllNotifications(): VRChatResponse =
        client.put {
            url { path(AUTH_API_PREFIX, USER_API_PREFIX, NOTIFICATIONS_API_PREFIX, "clear") }
        }.checkSuccess()

}
