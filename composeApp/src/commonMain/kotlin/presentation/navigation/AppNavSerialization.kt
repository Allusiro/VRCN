package com.vrcn.app.presentation.navigation

import com.vrcn.app.presentation.screens.scan.QrScannerScreen
import com.vrcn.app.presentation.screens.scan.MyQrCodeScreen
import androidx.navigation3.runtime.NavKey
import androidx.savedstate.serialization.SavedStateConfiguration
import com.vrcn.app.presentation.screens.auth.AuthAnimeScreen
import com.vrcn.app.presentation.screens.auth.AuthScreen
import com.vrcn.app.presentation.screens.auth.AccountLoginScreen
import com.vrcn.app.presentation.screens.auth.StartupAnimeScreen
import com.vrcn.app.presentation.screens.activity.FriendActivityTimelineScreen
import com.vrcn.app.presentation.screens.avatar.AvatarProfileScreen
import com.vrcn.app.presentation.screens.gallery.GalleryPickerScreen
import com.vrcn.app.presentation.screens.gallery.GalleryScreen
import com.vrcn.app.presentation.screens.favorites.FavoritesScreen
import com.vrcn.app.presentation.screens.favorites.MyGroupsScreen
import com.vrcn.app.presentation.screens.gallery.editor.PrintImageEditorScreen
import com.vrcn.app.presentation.screens.group.GroupProfileScreen
import com.vrcn.app.presentation.screens.home.HomeScreen
import com.vrcn.app.presentation.screens.inventory.InventoryScreen
import com.vrcn.app.presentation.screens.meetup.MeetupCardDisplayRoute
import com.vrcn.app.presentation.screens.meetup.MeetupCardEditorRoute
import com.vrcn.app.presentation.screens.notification.NotificationScreen
import com.vrcn.app.presentation.screens.search.GlobalSearchScreen
import com.vrcn.app.presentation.screens.settings.SettingsScreen
import com.vrcn.app.presentation.screens.settings.SettingsCategoryScreen
import com.vrcn.app.presentation.screens.settings.RewardCodeScreen
import com.vrcn.app.presentation.screens.settings.InviteMessageSlotsScreen
import com.vrcn.app.presentation.screens.settings.PlayerModerationListScreen
import com.vrcn.app.presentation.screens.settings.PlayerModerationCleanupScreen
import com.vrcn.app.presentation.screens.user.CardListDetailScreen
import com.vrcn.app.presentation.screens.user.FriendNetworkScreen
import com.vrcn.app.presentation.screens.user.MutualFriendsScreen
import com.vrcn.app.presentation.screens.user.UserProfileScreen
import com.vrcn.app.presentation.screens.world.RecentWorldsScreen
import com.vrcn.app.presentation.screens.world.WorldProfileScreen
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import kotlinx.serialization.modules.subclass

internal val appSavedStateConfiguration = SavedStateConfiguration {
    serializersModule = SerializersModule {
        polymorphic(NavKey::class) {
            subclass(StartupAnimeScreen::class, StartupAnimeScreen.serializer())
            subclass(AuthScreen::class, AuthScreen.serializer())
            subclass(AccountLoginScreen::class, AccountLoginScreen.serializer())
            subclass(AuthAnimeScreen::class, AuthAnimeScreen.serializer())
            subclass(HomeScreen::class, HomeScreen.serializer())
            subclass(InventoryScreen::class, InventoryScreen.serializer())
            subclass(FriendActivityTimelineScreen::class, FriendActivityTimelineScreen.serializer())
            subclass(GalleryScreen::class, GalleryScreen.serializer())
            subclass(FavoritesScreen::class, FavoritesScreen.serializer())
            subclass(MyGroupsScreen::class, MyGroupsScreen.serializer())
            subclass(GlobalSearchScreen::class, GlobalSearchScreen.serializer())
            subclass(QrScannerScreen::class, QrScannerScreen.serializer())
            subclass(MyQrCodeScreen::class, MyQrCodeScreen.serializer())
            subclass(GalleryPickerScreen::class, GalleryPickerScreen.serializer())
            subclass(PrintImageEditorScreen::class, PrintImageEditorScreen.serializer())
            subclass(FriendNetworkScreen::class, FriendNetworkScreen.serializer())
            subclass(UserProfileScreen::class, UserProfileScreen.serializer())
            subclass(MutualFriendsScreen::class, MutualFriendsScreen.serializer())
            subclass(AvatarProfileScreen::class, AvatarProfileScreen.serializer())
            subclass(GroupProfileScreen::class, GroupProfileScreen.serializer())
            subclass(WorldProfileScreen::class, WorldProfileScreen.serializer())
            subclass(RecentWorldsScreen::class, RecentWorldsScreen.serializer())
            subclass(CardListDetailScreen::class, CardListDetailScreen.serializer())
            subclass(MeetupCardDisplayRoute::class, MeetupCardDisplayRoute.serializer())
            subclass(MeetupCardEditorRoute::class, MeetupCardEditorRoute.serializer())
            subclass(SettingsScreen::class, SettingsScreen.serializer())
            subclass(SettingsCategoryScreen::class, SettingsCategoryScreen.serializer())
            subclass(RewardCodeScreen::class, RewardCodeScreen.serializer())
            subclass(InviteMessageSlotsScreen::class, InviteMessageSlotsScreen.serializer())
            subclass(PlayerModerationListScreen::class, PlayerModerationListScreen.serializer())
            subclass(PlayerModerationCleanupScreen::class, PlayerModerationCleanupScreen.serializer())
            subclass(NotificationScreen::class, NotificationScreen.serializer())
        }
    }
}
