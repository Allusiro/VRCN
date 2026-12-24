package com.vrcn.app

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.navigation3.scene.Scene
import com.vrcn.app.core.shared.SharedFlowCentre
import com.vrcn.app.presentation.animations.AuthAnimeToHomeTransition
import com.vrcn.app.presentation.animations.HomeToAuthAnimeTransition
import com.vrcn.app.presentation.animations.fadeScreenTransition
import com.vrcn.app.presentation.animations.slideScreenTransition
import com.vrcn.app.presentation.animations.SlideOrientation
import com.vrcn.app.presentation.compoments.SharedTransitionDialog
import com.vrcn.app.presentation.compoments.SharedTransitionScreen
import com.vrcn.app.presentation.compoments.SnackBarToastBox
import com.vrcn.app.presentation.compoments.FreeStoreAndBundlePrompt
import com.vrcn.app.presentation.compoments.OfficialLinkPrompt
import com.vrcn.app.presentation.compoments.NotificationLaunchHandler
import com.vrcn.app.presentation.designsystem.AppOverlayHost
import com.vrcn.app.presentation.designsystem.LocalAppOverlayBackHandler
import com.vrcn.app.presentation.extensions.isTransitioning
import com.vrcn.app.presentation.extensions.isTransitioningFromTo
import com.vrcn.app.presentation.extensions.isTransitioningOn
import com.vrcn.app.presentation.navigation.BackNavigationPolicy
import com.vrcn.app.presentation.navigation.AppNavigator
import com.vrcn.app.presentation.navigation.AppRoute
import com.vrcn.app.presentation.navigation.HandleBackNavigation
import com.vrcn.app.presentation.navigation.LocalBackNavigationPolicy
import com.vrcn.app.presentation.navigation.LocalNavigator
import com.vrcn.app.presentation.navigation.rememberAppNavigator
import com.vrcn.app.presentation.adaptive.LocalAppContentSize
import com.vrcn.app.presentation.adaptive.LocalAppWindowWidthClass
import com.vrcn.app.presentation.adaptive.appWindowWidthClass
import com.vrcn.app.presentation.screens.auth.AuthAnimeScreen
import com.vrcn.app.presentation.screens.auth.StartupAnimeScreen
import com.vrcn.app.presentation.screens.auth.VersionDialog
import com.vrcn.app.presentation.screens.gallery.GalleryScreen
import com.vrcn.app.presentation.screens.group.GroupProfileScreen
import com.vrcn.app.presentation.screens.home.HomeScreen
import com.vrcn.app.presentation.screens.home.drawer.PersonalDrawerDecorationHost
import com.vrcn.app.presentation.screens.meetup.MeetupCardDisplayRoute
import com.vrcn.app.presentation.screens.meetup.MeetupCardEditorRoute
import com.vrcn.app.presentation.screens.user.UserProfileScreen
import com.vrcn.app.presentation.screens.world.WorldProfileScreen
import com.vrcn.app.presentation.screens.home.pager.FriendLocationPagerModel
import com.vrcn.app.presentation.settings.LocalSettingsState
import com.vrcn.app.presentation.settings.SettingsProvider
import com.vrcn.app.network.websocket.WebSocketApi
import com.vrcn.app.presentation.screens.avatar.AvatarProfileScreen
import com.vrcn.app.presentation.screens.user.CardListDetailScreen
import com.vrcn.app.presentation.screens.user.MutualFriendsScreen
import com.vrcn.app.service.FriendActivityService
import com.vrcn.app.presentation.screens.scan.ScanLaunchHandler
import com.vrcn.app.service.ScanLaunchInbox
import com.vrcn.app.service.OfficialLinkInbox
import com.vrcn.app.service.NotificationLaunchInbox
import org.koin.compose.KoinContext
import org.koin.compose.koinInject

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun App(
    windowChrome: @Composable () -> Unit = {},
    officialLinkInbox: OfficialLinkInbox? = null,
    notificationLaunchInbox: NotificationLaunchInbox? = null,
    scanLaunchInbox: ScanLaunchInbox? = null,
) {
    val activeScanLaunchInbox = remember(scanLaunchInbox) { scanLaunchInbox ?: ScanLaunchInbox() }
    val backNavigationPolicy = remember { BackNavigationPolicy() }
    val navigator = rememberAppNavigator(StartupAnimeScreen)
    val activeOfficialLinkInbox = remember(officialLinkInbox) {
        officialLinkInbox ?: OfficialLinkInbox()
    }
    val activeNotificationLaunchInbox = remember(notificationLaunchInbox) {
        notificationLaunchInbox ?: NotificationLaunchInbox()
    }
    KoinContext {
        val webSocketApi = koinInject<WebSocketApi>()
        val friendLocationPagerModel = koinInject<FriendLocationPagerModel>()
        val friendActivityService = koinInject<FriendActivityService>()
        val platform = koinInject<AppPlatform>()
        SettingsProvider {
            val backgroundMonitoringEnabled = rememberUpdatedState(
                LocalSettingsState.current.value.backgroundFriendMonitoringEnabled
            )
            val heartbeatService = koinInject<com.vrcn.app.service.HeartbeatService>()
            LaunchedEffect(Unit) {
                heartbeatService.pingOnce()
            }
            LaunchedEffect(friendActivityService) {
                friendActivityService.onAppResumed()
            }
            LifecycleEventEffect(Lifecycle.Event.ON_STOP) {
                friendLocationPagerModel.onBackground()
                webSocketApi.onBackground(backgroundMonitoringEnabled.value)
                friendActivityService.onAppStopped()
            }
            LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
                friendActivityService.onAppResumed()
                webSocketApi.onForeground()
                friendLocationPagerModel.onForeground()
                if (backgroundMonitoringEnabled.value &&
                    SharedFlowCentre.currentSession.value != null
                ) {
                    platform.resetBackgroundFriendMonitoringTimer()
                }
            }
            Column(Modifier.fillMaxSize()) {
                windowChrome()
                BoxWithConstraints(
                    Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    val windowWidthClass = appWindowWidthClass(maxWidth)
                    CompositionLocalProvider(
                        LocalBackNavigationPolicy provides backNavigationPolicy,
                        LocalNavigator provides navigator,
                        LocalAppWindowWidthClass provides windowWidthClass,
                        LocalAppContentSize provides DpSize(maxWidth, maxHeight),
                    ) {
                        SnackBarToastBox(
                            Modifier
                                .systemBarsPadding()
                                .padding(vertical = 76.dp, horizontal = 12.dp)
                        ) {
                            // sheet 等整屏模态叠在页面之上、toast 之下；返回键先交给最上面的覆盖层
                            CompositionLocalProvider(LocalAppOverlayBackHandler provides OverlayBackHandler) {
                                AppOverlayHost {
                                    VersionDialog()
                                    ScanLaunchHandler(activeScanLaunchInbox, activeOfficialLinkInbox) { scanning ->
                                        OfficialLinkPrompt(navigator, activeOfficialLinkInbox, suppressClipboardInspection = scanning) {
                                            NotificationLaunchHandler(navigator, activeNotificationLaunchInbox)
                                            FreeStoreAndBundlePrompt(navigator, suppressPrompt = scanning)
                                            PersonalDrawerDecorationHost(homeInBackStack = HomeScreen in navigator.items) {
                                                SharedTransitionScreen(
                                                    navigator = navigator,
                                                    transitionSpec = { selectTransition(isPop = false) },
                                                    popTransitionSpec = { selectTransition(isPop = true) },
                                                ) { screen ->
                                                    SharedTransitionDialog(key = screen.key) {
                                                        screen.Content()
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private val OverlayBackHandler: @Composable (Boolean, () -> Unit) -> Unit = { enabled, onBack ->
    HandleBackNavigation(enabled, onBack)
}

fun AnimatedContentTransitionScope<Scene<AppRoute>>.selectTransition(isPop: Boolean): ContentTransform =
    when {
        isTransitioningOn<HomeScreen, UserProfileScreen>() -> slideScreenTransition(isPop)
        isTransitioningOn<HomeScreen, WorldProfileScreen>() -> slideScreenTransition(isPop)
        isTransitioningOn<HomeScreen, GroupProfileScreen>() -> slideScreenTransition(isPop)
        isTransitioningOn<HomeScreen, AvatarProfileScreen>() -> slideScreenTransition(isPop)
        // 首页头像与整张铭牌是同一个共享元素，主体运动由它承担，屏幕只淡入淡出。
        isTransitioningOn<HomeScreen, MeetupCardDisplayRoute>() -> fadeScreenTransition()
        isTransitioningOn<HomeScreen, MeetupCardEditorRoute>() -> fadeScreenTransition()
        isTransitioningOn<MeetupCardDisplayRoute, MeetupCardEditorRoute>() -> fadeScreenTransition()
        isTransitioningOn<MutualFriendsScreen, UserProfileScreen>() -> slideScreenTransition(isPop)
        isTransitioningOn<CardListDetailScreen, WorldProfileScreen>() -> slideScreenTransition(isPop)
        isTransitioningOn<CardListDetailScreen, AvatarProfileScreen>() -> slideScreenTransition(isPop)
        isTransitioningOn<UserProfileScreen, GroupProfileScreen>() -> slideScreenTransition(isPop)
        isTransitioningOn<UserProfileScreen, WorldProfileScreen>() -> slideScreenTransition(isPop)
        isTransitioningOn<UserProfileScreen, UserProfileScreen>() -> slideScreenTransition(isPop)
        isTransitioningOn<UserProfileScreen, GalleryScreen>() -> slideScreenTransition(isPop, SlideOrientation.Horizontal)
        isTransitioningFromTo<HomeScreen, AuthAnimeScreen>() -> HomeToAuthAnimeTransition
        isTransitioningFromTo<AuthAnimeScreen, HomeScreen>() -> AuthAnimeToHomeTransition
        isTransitioning<StartupAnimeScreen>() -> ContentTransform(EnterTransition.None, ExitTransition.None)
        isTransitioning<AuthAnimeScreen>() -> ContentTransform(EnterTransition.None, ExitTransition.None)
        else -> slideScreenTransition(isPop, SlideOrientation.Horizontal)
    }
