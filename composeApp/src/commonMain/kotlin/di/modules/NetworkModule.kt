package com.vrcn.app.di.modules

import com.vrcn.app.network.api.appstore.AppStoreApi
import com.vrcn.app.network.api.avatars.AvatarModerationApi
import com.vrcn.app.network.api.avatars.AvatarsApi
import com.vrcn.app.network.api.auth.AuthApi
import com.vrcn.app.network.api.economy.EconomyApi
import com.vrcn.app.network.api.favorite.FavoriteApi
import com.vrcn.app.network.api.feedback.FeedbackApi
import com.vrcn.app.network.api.files.FileApi
import com.vrcn.app.network.api.friends.FriendsApi
import com.vrcn.app.network.api.github.GitHubApi
import com.vrcn.app.network.api.groups.GroupsApi
import com.vrcn.app.network.api.instances.InstancesApi
import com.vrcn.app.network.api.inventory.InventoryApi
import com.vrcn.app.network.api.invite.InviteApi
import com.vrcn.app.network.api.notification.NotificationApi
import com.vrcn.app.network.api.playermoderation.PlayerChatboxModerationApi
import com.vrcn.app.network.api.playermoderation.PlayerModerationApi
import com.vrcn.app.network.api.prints.PrintsApi
import com.vrcn.app.network.api.profile.ProfileAppearanceApi
import com.vrcn.app.network.api.status.VrchatStatusApi
import com.vrcn.app.network.api.users.UsersApi
import com.vrcn.app.network.api.worlds.WorldsApi
import com.vrcn.app.network.supports.ApiNoticeCenter
import com.vrcn.app.network.supports.configureApiClient
import com.vrcn.app.network.websocket.WebSocketApi
import io.ktor.client.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.plugins.cookies.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.json.Json
import org.koin.core.definition.Definition
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.onClose
import org.koin.dsl.module

internal val networkModule = module(true) {
    singleOf(::AuthApi)
    singleOf(::AvatarsApi)
    singleOf(::AvatarModerationApi)
    singleOf(::FileApi)
    singleOf(::FriendsApi)
    singleOf(::InstancesApi)
    singleOf(::UsersApi)
    singleOf(::NotificationApi)
    singleOf(::PlayerChatboxModerationApi)
    singleOf(::PlayerModerationApi)
    singleOf(::InviteApi)
    singleOf(::WorldsApi)
    singleOf(::FavoriteApi)
    singleOf(::FeedbackApi)
    singleOf(::WebSocketApi) {
        onClose { it?.close() }
    }
    singleOf(::GitHubApi)
    singleOf(::AppStoreApi)
    singleOf(::GroupsApi)
    singleOf(::PrintsApi)
    singleOf(::ProfileAppearanceApi)
    singleOf(::VrchatStatusApi)
    singleOf(::InventoryApi)
    singleOf(::EconomyApi)
    singleOf(::ApiNoticeCenter)
    single<HttpClient> { apiClientDefinition(it) }
    single { createNetworkJson() }
}

internal fun createNetworkJson() = Json {
    ignoreUnknownKeys = true
    coerceInputValues = true
    encodeDefaults = true
    explicitNulls = false
    prettyPrint = true
    isLenient = true
}

private val apiClientDefinition: Definition<HttpClient> = {
    HttpClient {
        configureApiClient(
            apiNoticeCenter = get(),
            webSocketJson = get(),
        )
        // api的json序列化器
        install(ContentNegotiation) {
            json(get())
        }
        install(HttpCookies) {
            this.storage = get()
        }
//        install(HttpCallValidator){
//            handleResponseExceptionWithRequest{ cause, request ->
//                SharedFlowCentre.toastText.emit(ToastText.Error(cause.message?: "Unknown error occurred in ${request.url}"))
//            }
//        }
    }
}
