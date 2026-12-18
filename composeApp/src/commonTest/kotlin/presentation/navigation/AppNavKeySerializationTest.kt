package com.vrcn.app.presentation.navigation

import androidx.navigation3.runtime.NavKey
import com.vrcn.app.presentation.screens.scan.QrScannerScreen
import com.vrcn.app.presentation.screens.scan.MyQrCodeScreen
import com.vrcn.app.presentation.screens.auth.AuthAnimeScreen
import com.vrcn.app.presentation.screens.auth.AuthScreen
import com.vrcn.app.presentation.screens.auth.AccountLoginScreen
import com.vrcn.app.presentation.screens.auth.StartupAnimeScreen
import com.vrcn.app.presentation.screens.activity.FriendActivityTimelineScreen
import com.vrcn.app.presentation.screens.avatar.AvatarProfileScreen
import com.vrcn.app.presentation.screens.avatar.data.AvatarProfileVo
import com.vrcn.app.presentation.screens.favorites.FavoritesScreen
import com.vrcn.app.presentation.screens.favorites.MyGroupsScreen
import com.vrcn.app.presentation.screens.gallery.GalleryScreen
import com.vrcn.app.presentation.screens.gallery.editor.PrintImageEditorScreen
import com.vrcn.app.presentation.screens.group.GroupProfileScreen
import com.vrcn.app.presentation.screens.group.data.GroupProfileVo
import com.vrcn.app.presentation.screens.home.HomeScreen
import com.vrcn.app.presentation.screens.inventory.InventoryScreen
import com.vrcn.app.presentation.screens.meetup.MeetupCardDisplayRoute
import com.vrcn.app.presentation.screens.meetup.MeetupCardEditorRoute
import com.vrcn.app.presentation.screens.notification.NotificationScreen
import com.vrcn.app.presentation.screens.search.GlobalSearchScreen
import com.vrcn.app.presentation.screens.settings.SettingsScreen
import com.vrcn.app.presentation.screens.settings.SettingsCategory
import com.vrcn.app.presentation.screens.settings.SettingsCategoryScreen
import com.vrcn.app.presentation.screens.settings.RewardCodeScreen
import com.vrcn.app.presentation.screens.settings.InviteMessageSlotsScreen
import com.vrcn.app.presentation.screens.settings.PlayerModerationListScreen
import com.vrcn.app.presentation.screens.settings.PlayerModerationCleanupScreen
import com.vrcn.app.presentation.screens.user.CardListDetailScreen
import com.vrcn.app.presentation.screens.user.CardScreenType
import com.vrcn.app.presentation.screens.user.FriendNetworkScreen
import com.vrcn.app.presentation.screens.user.MutualFriendsScreen
import com.vrcn.app.presentation.screens.user.UserProfileScreen
import com.vrcn.app.presentation.screens.user.data.UserProfileVo
import com.vrcn.app.presentation.screens.world.RecentWorldsScreen
import com.vrcn.app.presentation.screens.world.WorldProfileScreen
import com.vrcn.app.presentation.screens.world.data.WorldProfileVo
import kotlinx.serialization.ExperimentalSerializationApi
import kotlin.test.Test
import kotlin.test.assertNotNull

@OptIn(ExperimentalSerializationApi::class)
class AppNavKeySerializationTest {
    @Test
    fun everyAppRouteHasAPolymorphicNavKeySerializer() {
        val routes = listOf(
            StartupAnimeScreen,
            AuthScreen,
            AccountLoginScreen(userId = "usr_test"),
            AuthAnimeScreen(isAuthed = true),
            HomeScreen,
            InventoryScreen,
            FriendActivityTimelineScreen,
            FavoritesScreen,
            MyGroupsScreen,
            GlobalSearchScreen,
            QrScannerScreen,
            MyQrCodeScreen("usr_test"),
            GalleryScreen,
            PrintImageEditorScreen(sessionId = "session_test"),
            FriendNetworkScreen,
            UserProfileScreen(UserProfileVo(id = "usr_test")),
            MutualFriendsScreen(userId = "usr_test", userName = "Test User"),
            AvatarProfileScreen(AvatarProfileVo(avatarId = "avtr_test")),
            GroupProfileScreen(GroupProfileVo(groupId = "grp_test")),
            WorldProfileScreen(WorldProfileVo(worldId = "wrld_test")),
            RecentWorldsScreen,
            CardListDetailScreen(
                title = "Worlds",
                items = emptyList(),
                sectionKey = "worlds",
                screenType = CardScreenType.WORLD,
            ),
            MeetupCardDisplayRoute(ownerUserId = "usr_test"),
            MeetupCardEditorRoute(ownerUserId = "usr_test"),
            SettingsScreen,
            SettingsCategoryScreen(SettingsCategory.AccountSecurity),
            RewardCodeScreen,
            InviteMessageSlotsScreen,
            PlayerModerationListScreen,
            PlayerModerationCleanupScreen,
            NotificationScreen(targetNotificationId = "notification_test"),
        )

        routes.forEach { route ->
            assertNotNull(
                appSavedStateConfiguration.serializersModule.getPolymorphic(NavKey::class, route),
                "Missing NavKey serializer for ${route::class.qualifiedName}",
            )
        }
    }
}
