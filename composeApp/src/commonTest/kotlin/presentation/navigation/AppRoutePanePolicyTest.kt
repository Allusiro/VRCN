package com.vrcn.app.presentation.navigation

import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import com.vrcn.app.presentation.screens.auth.AuthAnimeScreen
import com.vrcn.app.presentation.screens.auth.AuthScreen
import com.vrcn.app.presentation.screens.auth.StartupAnimeScreen
import com.vrcn.app.presentation.screens.avatar.AvatarProfileScreen
import com.vrcn.app.presentation.screens.avatar.data.AvatarProfileVo
import com.vrcn.app.presentation.screens.gallery.GalleryScreen
import com.vrcn.app.presentation.screens.favorites.FavoritesScreen
import com.vrcn.app.presentation.screens.favorites.MyGroupsScreen
import com.vrcn.app.presentation.screens.gallery.editor.PrintImageEditorScreen
import com.vrcn.app.presentation.screens.group.GroupProfileScreen
import com.vrcn.app.presentation.screens.group.data.GroupProfileVo
import com.vrcn.app.presentation.screens.home.HomeScreen
import com.vrcn.app.presentation.screens.inventory.InventoryScreen
import com.vrcn.app.presentation.screens.search.GlobalSearchScreen
import com.vrcn.app.presentation.screens.user.CardListDetailScreen
import com.vrcn.app.presentation.screens.user.CardScreenType
import com.vrcn.app.presentation.screens.user.FriendNetworkScreen
import com.vrcn.app.presentation.screens.user.MutualFriendsScreen
import com.vrcn.app.presentation.screens.user.UserProfileScreen
import com.vrcn.app.presentation.screens.user.data.UserProfileVo
import com.vrcn.app.presentation.screens.world.RecentWorldsScreen
import com.vrcn.app.presentation.screens.world.WorldProfileScreen
import com.vrcn.app.presentation.screens.world.data.WorldProfileVo
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
class AppRoutePanePolicyTest {
    @Test
    fun homeFavoritesAndSearchUseTheListPane() {
        assertEquals(AppRoutePane.List, HomeScreen.pane)
        assertEquals(AppRoutePane.List, FavoritesScreen.pane)
        assertEquals(AppRoutePane.List, GlobalSearchScreen.pane)
    }

    @Test
    fun profileAndDrillDownRoutesStayInTheDetailPane() {
        val routes = listOf(
            UserProfileScreen(UserProfileVo(id = "usr_test")),
            WorldProfileScreen(WorldProfileVo(worldId = "wrld_test")),
            GroupProfileScreen(GroupProfileVo(groupId = "grp_test")),
            AvatarProfileScreen(AvatarProfileVo(avatarId = "avtr_test")),
            MutualFriendsScreen(userId = "usr_test", userName = "Test User"),
            RecentWorldsScreen,
            CardListDetailScreen(
                title = "Worlds",
                items = emptyList(),
                sectionKey = "worlds",
                screenType = CardScreenType.WORLD,
            ),
        )

        assertEquals(List(routes.size) { AppRoutePane.Detail }, routes.map(AppRoute::pane))
    }

    @Test
    fun independentTasksUseTheFullWindow() {
        val routes = listOf(
            GalleryScreen,
            MyGroupsScreen,
            PrintImageEditorScreen(sessionId = "session_test"),
            FriendNetworkScreen,
            InventoryScreen,
            StartupAnimeScreen,
            AuthScreen,
            AuthAnimeScreen(isAuthed = true),
        )

        assertEquals(List(routes.size) { AppRoutePane.FullWindow }, routes.map(AppRoute::pane))
    }

    @Test
    fun onlyListAndDetailRoutesParticipateInTheAdaptiveScene() {
        assertTrue(HomeScreen.adaptivePaneMetadata().isNotEmpty())
        assertTrue(
            UserProfileScreen(UserProfileVo(id = "usr_test"))
                .adaptivePaneMetadata()
                .isNotEmpty()
        )
        assertTrue(GalleryScreen.adaptivePaneMetadata().isEmpty())
        assertTrue(FavoritesScreen.adaptivePaneMetadata().isNotEmpty())
        assertTrue(MyGroupsScreen.adaptivePaneMetadata().isEmpty())
        assertTrue(GlobalSearchScreen.adaptivePaneMetadata().isNotEmpty())
        assertTrue(FriendNetworkScreen.adaptivePaneMetadata().isEmpty())
        assertTrue(InventoryScreen.adaptivePaneMetadata().isEmpty())
    }
}
