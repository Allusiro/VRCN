package com.vrcn.app.presentation.screens.home.pager

import com.russhwolf.settings.MapSettings
import com.vrcn.app.core.shared.AccountWebSocketEvent
import com.vrcn.app.core.shared.SharedFlowCentre
import com.vrcn.app.di.supports.PersistentCookiesStorage
import com.vrcn.app.network.api.attributes.LocationType
import com.vrcn.app.network.api.attributes.UserStatus
import com.vrcn.app.network.api.auth.AuthApi
import com.vrcn.app.network.api.friends.FriendsApi
import com.vrcn.app.network.api.groups.GroupsApi
import com.vrcn.app.network.api.instances.InstancesApi
import com.vrcn.app.network.api.users.UsersApi
import com.vrcn.app.network.websocket.data.WebSocketEvent
import com.vrcn.app.network.websocket.data.content.FriendActiveContent
import com.vrcn.app.network.websocket.data.content.FriendLocationContent
import com.vrcn.app.network.websocket.data.content.FriendOnlineContent
import com.vrcn.app.network.websocket.data.content.UserContent
import com.vrcn.app.network.websocket.data.type.FriendEvents
import com.vrcn.app.service.AuthService
import com.vrcn.app.service.FriendService
import com.vrcn.app.service.data.AccountDto
import com.vrcn.app.storage.AccountCacheManager
import com.vrcn.app.storage.AccountDao
import com.vrcn.app.storage.InMemorySecureStorage
import com.vrcn.app.storage.InMemoryFriendListCacheStore
import com.vrcn.app.storage.InMemoryUserProfileCacheStore
import com.vrcn.app.storage.meetup.MeetupCardAssetStore
import com.vrcn.app.storage.meetup.MeetupCardConfigDao
import com.vrcn.app.testing.MainDispatcherTest
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.yield
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.koin.core.logger.EmptyLogger
import okio.Path.Companion.toPath
import okio.fakefilesystem.FakeFileSystem
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

@OptIn(ExperimentalCoroutinesApi::class)
class LateSessionConsumerIntegrationTest : MainDispatcherTest() {
    @Test
    fun currentSessionPresenceEventsReachGlobalStateAndLateLocationConsumer() = runBlocking {
        SharedFlowCentre.emitLogout()
        val account = AccountDto(
            userId = "usr_late_consumer",
            username = "late-consumer",
        )
        SharedFlowCentre.emitAuthenticated(account)
        val session = assertNotNull(SharedFlowCentre.currentSession.value)

        val json = Json { ignoreUnknownKeys = true }
        val client = testClient(json)
        val accountDao = AccountDao(MapSettings(), InMemorySecureStorage()).also { it.saveAccountInfo(account) }
        val friendListCacheStore = InMemoryFriendListCacheStore()
        val cacheManager = AccountCacheManager(
            friendListCacheStore = friendListCacheStore,
            userProfileCacheStore = InMemoryUserProfileCacheStore(),
            friendActivityStore = com.vrcn.app.storage.NoOpFriendActivityCacheStore,
            meetupCardConfigDao = MeetupCardConfigDao(MapSettings()),
            meetupCardAssetStore = MeetupCardAssetStore(
                FakeFileSystem(),
                "/meetup-assets".toPath(),
            ),
        )
        val authService = AuthService(
            authApi = AuthApi(client),
            accountDao = accountDao,
            cookiesStorage = PersistentCookiesStorage(EmptyLogger()),
            accountCacheManager = cacheManager,
        )
        val friendService = FriendService(
            friendsApi = FriendsApi(client),
            authService = authService,
            json = json,
            friendListCacheStore = friendListCacheStore,
            accountCacheManager = cacheManager,
            logger = EmptyLogger(),
        )
        val locationModel = FriendLocationPagerModel(
            friendService = friendService,
            usersApi = UsersApi(client),
            groupsApi = GroupsApi(client),
            instancesApi = InstancesApi(client),
            authService = authService,
        )

        try {
            val friendId = "usr_realtime_friend"
            val event = activeFriendEvent(json, friendId)
            withTimeout(3_000) {
                while (
                    friendId !in friendService.friendState.value ||
                    friendId !in locationModel.friendLocationsByUser.value
                ) {
                    SharedFlowCentre.emitWebSocket(AccountWebSocketEvent(session.token, event))
                    yield()
                }
            }

            assertEquals(friendId, friendService.friendState.value.getValue(friendId).id)
            assertEquals(
                LocationType.Web.value,
                locationModel.friendLocationsByUser.value.getValue(friendId).location,
            )

            val onlineEvent = onlineFriendEvent(json, friendId)
            withTimeout(3_000) {
                while (
                    friendService.friendState.value[friendId]?.location != LocationType.Private.value ||
                    locationModel.friendLocationsByUser.value[friendId]?.location != LocationType.Private.value
                ) {
                    SharedFlowCentre.emitWebSocket(AccountWebSocketEvent(session.token, onlineEvent))
                    yield()
                }
            }

            val instanceLocation = "wrld_realtime:instance"
            val locationEvent = locationFriendEvent(json, friendId, instanceLocation)
            withTimeout(3_000) {
                while (
                    friendService.friendState.value[friendId]?.location != instanceLocation ||
                    locationModel.friendLocationsByUser.value[friendId]?.location != instanceLocation
                ) {
                    SharedFlowCentre.emitWebSocket(AccountWebSocketEvent(session.token, locationEvent))
                    yield()
                }
            }
        } finally {
            locationModel.close()
            friendService.dispose()
            SharedFlowCentre.emitLogout()
            client.close()
        }
    }

    private fun testClient(json: Json) = HttpClient(MockEngine) {
        engine {
            addHandler { request ->
                when (request.url.encodedPath) {
                    "/auth/user/friends" -> respond(
                        content = "[]",
                        status = HttpStatusCode.OK,
                        headers = headersOf(HttpHeaders.ContentType, "application/json"),
                    )
                    "/auth/user" -> respond(
                        content = "unavailable",
                        status = HttpStatusCode.InternalServerError,
                    )
                    else -> error("Unexpected request: ${request.url}")
                }
            }
        }
        install(ContentNegotiation) { json(json) }
    }

    private fun activeFriendEvent(json: Json, friendId: String) = WebSocketEvent(
        type = FriendEvents.FriendActive.typeName,
        content = json.encodeToString(
            FriendActiveContent(
                userId = friendId,
                user = UserContent(
                    allowAvatarCopying = true,
                    bio = null,
                    bioLinks = emptyList(),
                    currentAvatarImageUrl = "",
                    currentAvatarTags = emptyList(),
                    currentAvatarThumbnailImageUrl = "",
                    dateJoined = "",
                    developerType = "none",
                    displayName = "Realtime Friend",
                    friendKey = "",
                    id = friendId,
                    isFriend = true,
                    lastActivity = "",
                    lastLogin = "",
                    lastPlatform = "web",
                    profilePicOverride = "",
                    state = "active",
                    status = UserStatus.Active,
                    statusDescription = "",
                    tags = emptyList(),
                    userIcon = "",
                    pronouns = null,
                ),
            )
        ),
    )

    private fun onlineFriendEvent(json: Json, friendId: String) = WebSocketEvent(
        type = FriendEvents.FriendOnline.typeName,
        content = json.encodeToString(
            FriendOnlineContent(
                location = LocationType.Private.value,
                platform = "web",
                travelingToLocation = "",
                userId = friendId,
                worldId = "",
            )
        ),
    )

    private fun locationFriendEvent(json: Json, friendId: String, location: String) = WebSocketEvent(
        type = FriendEvents.FriendLocation.typeName,
        content = json.encodeToString(
            FriendLocationContent(
                canRequestInvite = true,
                location = location,
                travelingToLocation = "",
                userId = friendId,
                worldId = location.substringBefore(':'),
            )
        ),
    )
}
