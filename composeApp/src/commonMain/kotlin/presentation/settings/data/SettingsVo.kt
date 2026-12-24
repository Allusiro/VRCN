package com.vrcn.app.presentation.settings.data

import com.vrcn.app.presentation.settings.locale.LanguageTag
import com.vrcn.app.presentation.settings.theme.ThemeColor
import com.vrcn.app.service.FriendPresenceFilter

data class SettingsVo(
    val isDarkTheme: Boolean?,
    val languageTag: LanguageTag,
    val themeColor: ThemeColor,
    val friendPresenceNotificationsEnabled: Boolean = false,
    val friendOfflineNotificationsEnabled: Boolean = false,
    val notificationCompatibilityModeEnabled: Boolean = false,
    val boopNotificationsEnabled: Boolean = false,
    val friendRequestNotificationsEnabled: Boolean = false,
    val groupAnnouncementNotificationsEnabled: Boolean = false,
    val vrchatStatusNotificationsEnabled: Boolean = false,
    val friendPresenceFilter: FriendPresenceFilter = FriendPresenceFilter.Default,
    val backgroundFriendMonitoringEnabled: Boolean = false,
    val clipboardReadingEnabled: Boolean = true,
    val drawerProfileEffectEnabled: Boolean = true,
    val drawerIconFrameEnabled: Boolean = true,
    val freeStoreItemNotificationsEnabled: Boolean = true,
    val inventoryBundleNotificationsEnabled: Boolean = true,
)