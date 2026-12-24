package com.vrcn.app.presentation.screens.settings

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.runDesktopComposeUiTest
import com.russhwolf.settings.MapSettings
import com.vrcn.app.AppPlatform
import com.vrcn.app.DesktopAppPlatform
import com.vrcn.app.core.shared.SharedFlowCentre
import com.vrcn.app.di.supports.PersistentCookiesStorage
import com.vrcn.app.network.api.auth.AuthApi
import com.vrcn.app.presentation.designsystem.AppTheme
import com.vrcn.app.presentation.navigation.AppNavigator
import com.vrcn.app.presentation.navigation.AppRoute
import com.vrcn.app.presentation.navigation.LocalNavigator
import com.vrcn.app.presentation.screens.auth.AuthAnimeScreen
import com.vrcn.app.presentation.settings.LocalSettingsState
import com.vrcn.app.presentation.settings.data.SettingsVo
import com.vrcn.app.presentation.settings.locale.LanguageTag
import com.vrcn.app.presentation.settings.locale.LocaleStringsZhHans
import com.vrcn.app.presentation.settings.theme.ThemeColor
import com.vrcn.app.service.AuthService
import com.vrcn.app.service.data.AccountDto
import com.vrcn.app.storage.AccountCacheManager
import com.vrcn.app.storage.AccountDao
import com.vrcn.app.storage.InMemoryFriendListCacheStore
import com.vrcn.app.storage.InMemorySecureStorage
import com.vrcn.app.storage.InMemoryUserProfileCacheStore
import com.vrcn.app.storage.NoOpFriendActivityCacheStore
import com.vrcn.app.storage.meetup.MeetupCardAssetStore
import com.vrcn.app.storage.meetup.MeetupCardConfigDao
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import kotlinx.coroutines.runBlocking
import okio.Path.Companion.toPath
import okio.fakefilesystem.FakeFileSystem
import org.koin.compose.KoinApplication
import org.koin.core.logger.EmptyLogger
import org.koin.dsl.module
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class AccountSecurityRemovalTest {
    @Test
    fun longPressRequiresConfirmationAndRemovingTheCurrentAccountNavigatesToSignIn() =
        runDesktopComposeUiTest(width = 400, height = 600) {
            val current = AccountDto(userId = "usr_moon", username = "月见", password = "fixture")
            val other = AccountDto(userId = "usr_whale", username = "蓝鲸", password = "fixture")
            val dao = AccountDao(MapSettings(), InMemorySecureStorage()).apply {
                saveAccountInfo(other)
                saveAccountInfo(current)
            }
            val route = SettingsCategoryScreen(SettingsCategory.AccountSecurity)
            val navigator = AppNavigator(mutableStateListOf<AppRoute>(route))
            val locale = LocaleStringsZhHans
            val client = HttpClient(MockEngine { error("Removing a saved account should work offline") })
            val service = AuthService(
                authApi = AuthApi(client),
                accountDao = dao,
                cookiesStorage = PersistentCookiesStorage(EmptyLogger()),
                accountCacheManager = AccountCacheManager(
                    friendListCacheStore = InMemoryFriendListCacheStore(),
                    userProfileCacheStore = InMemoryUserProfileCacheStore(),
                    friendActivityStore = NoOpFriendActivityCacheStore,
                    meetupCardConfigDao = MeetupCardConfigDao(MapSettings()),
                    meetupCardAssetStore = MeetupCardAssetStore(FakeFileSystem(), "/assets".toPath()),
                ),
            )
            try {
                runBlocking { SharedFlowCentre.emitAuthenticated(current) }
                setContent {
                    KoinApplication(application = {
                        modules(module {
                            single { service }
                            single<AppPlatform> { DesktopAppPlatform() }
                        })
                    }) {
                        AppTheme(dark = false) {
                            CompositionLocalProvider(
                                LocalNavigator provides navigator,
                                LocalSettingsState provides mutableStateOf(
                                    SettingsVo(false, LanguageTag.ZH_HANS, ThemeColor.Default)
                                ),
                            ) {
                                route.Content()
                            }
                        }
                    }
                }
                onNodeWithText(other.username).performTouchInput { longClick() }
                onNodeWithText(locale.settingsRemoveAccountMessage.replaceFirst("%s", other.username)).assertIsDisplayed()
                onNodeWithText(locale.cancel).performClick()
                onNodeWithText(other.username).assertIsDisplayed()
                runOnIdle {
                    assertEquals(route, navigator.lastItem)
                    assertEquals(setOf(current.userId, other.userId), dao.accountDtoList().map { it.userId }.toSet())
                }

                onNodeWithText(other.username).performTouchInput { longClick() }
                onNodeWithText(locale.remove).performClick()
                onNodeWithText(other.username).assertDoesNotExist()
                runOnIdle { assertEquals(route, navigator.lastItem) }

                onNodeWithText(current.username).performTouchInput { longClick() }
                onNodeWithText(locale.settingsRemoveCurrentAccountMessage.replaceFirst("%s", current.username)).assertIsDisplayed()
                onNodeWithText(locale.remove).performClick()
                runOnIdle {
                    assertEquals(AuthAnimeScreen(false), navigator.lastItem)
                    assertEquals(emptyList(), dao.accountDtoList())
                }
            } finally {
                runBlocking {
                    service.closeAndJoin()
                    SharedFlowCentre.emitLogout()
                }
                client.close()
            }
        }

}