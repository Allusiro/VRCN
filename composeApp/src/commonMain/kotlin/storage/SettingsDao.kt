package com.vrcn.app.storage

import com.russhwolf.settings.Settings
import com.vrcn.app.service.FriendPresenceFilter
import com.vrcn.app.storage.data.SettingsData
import kotlinx.serialization.json.Json

private val filterJson = Json { ignoreUnknownKeys = true }

class SettingsDao(
    private val settingsSettings: Settings
) {

    var settings: SettingsData
        get() {
            return SettingsData(
                isDarkTheme = settingsSettings.getBooleanOrNull(DaoKeys.Settings.IS_DARK_THEME_KEY),
                themeColor = settingsSettings.getStringOrNull(DaoKeys.Settings.THEME_COLOR_KEY),
                languageTag = settingsSettings.getStringOrNull(DaoKeys.Settings.LANGUAGE_TAG_KEY),
                friendPresenceNotificationsEnabled = friendPresenceNotificationsEnabled,
                friendOfflineNotificationsEnabled = friendOfflineNotificationsEnabled,
                boopNotificationsEnabled = boopNotificationsEnabled,
                friendRequestNotificationsEnabled = friendRequestNotificationsEnabled,
                groupAnnouncementNotificationsEnabled = groupAnnouncementNotificationsEnabled,
                vrchatStatusNotificationsEnabled = vrchatStatusNotificationsEnabled,
                friendPresenceFilter = friendPresenceFilter,
                backgroundFriendMonitoringEnabled = backgroundFriendMonitoringEnabled,
                clipboardReadingEnabled = clipboardReadingEnabled,
            )
        }
        set(value) {
            value.isDarkTheme?.let {
                settingsSettings.putBoolean(DaoKeys.Settings.IS_DARK_THEME_KEY, it)
            } ?: settingsSettings.remove(DaoKeys.Settings.IS_DARK_THEME_KEY)

            value.themeColor?.let {
                settingsSettings.putString(DaoKeys.Settings.THEME_COLOR_KEY, it)
            }

            value.languageTag?.let {
                settingsSettings.putString(DaoKeys.Settings.LANGUAGE_TAG_KEY, it)
            }
            friendPresenceNotificationsEnabled = value.friendPresenceNotificationsEnabled
            friendOfflineNotificationsEnabled = value.friendOfflineNotificationsEnabled
            boopNotificationsEnabled = value.boopNotificationsEnabled
            friendRequestNotificationsEnabled = value.friendRequestNotificationsEnabled
            groupAnnouncementNotificationsEnabled = value.groupAnnouncementNotificationsEnabled
            vrchatStatusNotificationsEnabled = value.vrchatStatusNotificationsEnabled
            friendPresenceFilter = value.friendPresenceFilter
            backgroundFriendMonitoringEnabled = value.backgroundFriendMonitoringEnabled
            clipboardReadingEnabled = value.clipboardReadingEnabled
        }

    var rememberVersion: String?
        get() = settingsSettings.getStringOrNull(DaoKeys.Settings.REMEMBER_VERSION_KEY)
        set(value) = value.let {
            if (!it.isNullOrEmpty()) {
                settingsSettings.putString(DaoKeys.Settings.REMEMBER_VERSION_KEY, it)
            } else {
                settingsSettings.remove(DaoKeys.Settings.REMEMBER_VERSION_KEY)
            }
        }

    var friendPresenceNotificationsEnabled: Boolean
        get() = settingsSettings.getBoolean(DaoKeys.Settings.FRIEND_PRESENCE_NOTIFICATIONS_ENABLED_KEY, false)
        set(value) = settingsSettings.putBoolean(DaoKeys.Settings.FRIEND_PRESENCE_NOTIFICATIONS_ENABLED_KEY, value)

    /** 下线提醒默认关闭：多数人只关心谁上线了。 */
    var friendOfflineNotificationsEnabled: Boolean
        get() = settingsSettings.getBoolean(DaoKeys.Settings.FRIEND_OFFLINE_NOTIFICATIONS_ENABLED_KEY, false)
        set(value) = settingsSettings.putBoolean(DaoKeys.Settings.FRIEND_OFFLINE_NOTIFICATIONS_ENABLED_KEY, value)

    var boopNotificationsEnabled: Boolean
        get() = settingsSettings.getBoolean(DaoKeys.Settings.BOOP_NOTIFICATIONS_ENABLED_KEY, false)
        set(value) = settingsSettings.putBoolean(DaoKeys.Settings.BOOP_NOTIFICATIONS_ENABLED_KEY, value)

    var friendRequestNotificationsEnabled: Boolean
        get() = settingsSettings.getBoolean(DaoKeys.Settings.FRIEND_REQUEST_NOTIFICATIONS_ENABLED_KEY, false)
        set(value) = settingsSettings.putBoolean(DaoKeys.Settings.FRIEND_REQUEST_NOTIFICATIONS_ENABLED_KEY, value)

    var groupAnnouncementNotificationsEnabled: Boolean
        get() = settingsSettings.getBoolean(DaoKeys.Settings.GROUP_ANNOUNCEMENT_NOTIFICATIONS_ENABLED_KEY, false)
        set(value) = settingsSettings.putBoolean(DaoKeys.Settings.GROUP_ANNOUNCEMENT_NOTIFICATIONS_ENABLED_KEY, value)

    var vrchatStatusNotificationsEnabled: Boolean
        get() = settingsSettings.getBoolean(DaoKeys.Settings.VRCHAT_STATUS_NOTIFICATIONS_ENABLED_KEY, false)
        set(value) {
            settingsSettings.putBoolean(DaoKeys.Settings.VRCHAT_STATUS_NOTIFICATIONS_ENABLED_KEY, value)
            if (!value) lastVrchatStatusIndicator = null
        }

    var lastVrchatStatusIndicator: String?
        get() = settingsSettings.getStringOrNull(DaoKeys.Settings.LAST_VRCHAT_STATUS_INDICATOR_KEY)
        set(value) {
            value?.takeIf(String::isNotBlank)?.let {
                settingsSettings.putString(DaoKeys.Settings.LAST_VRCHAT_STATUS_INDICATOR_KEY, it)
            } ?: settingsSettings.remove(DaoKeys.Settings.LAST_VRCHAT_STATUS_INDICATOR_KEY)
        }

    /** 名单是结构化数据，Settings 只能存字符串，因此整体序列化；解析失败按默认值处理。 */
    var friendPresenceFilter: FriendPresenceFilter
        get() = settingsSettings.getStringOrNull(DaoKeys.Settings.PRESENCE_FILTER_KEY)
            ?.let { runCatching { filterJson.decodeFromString<FriendPresenceFilter>(it) }.getOrNull() }
            ?: FriendPresenceFilter.Default
        set(value) = settingsSettings.putString(
            DaoKeys.Settings.PRESENCE_FILTER_KEY,
            filterJson.encodeToString(value),
        )

    var backgroundFriendMonitoringEnabled: Boolean
        get() = settingsSettings.getBoolean(DaoKeys.Settings.BACKGROUND_FRIEND_MONITORING_ENABLED_KEY, false)
        set(value) = settingsSettings.putBoolean(DaoKeys.Settings.BACKGROUND_FRIEND_MONITORING_ENABLED_KEY, value)

    var clipboardReadingEnabled: Boolean
        get() = settingsSettings.getBoolean(DaoKeys.Settings.CLIPBOARD_READING_ENABLED_KEY, true)
        set(value) = settingsSettings.putBoolean(DaoKeys.Settings.CLIPBOARD_READING_ENABLED_KEY, value)

    /** 上次真正读取剪贴板时的变化标记；重启 App 后剪贴板没变也不用再读一次。 */
    var lastClipboardChangeToken: Long?
        get() = settingsSettings.getLongOrNull(DaoKeys.Settings.LAST_CLIPBOARD_CHANGE_TOKEN_KEY)
        set(value) {
            value?.let {
                settingsSettings.putLong(DaoKeys.Settings.LAST_CLIPBOARD_CHANGE_TOKEN_KEY, it)
            } ?: settingsSettings.remove(DaoKeys.Settings.LAST_CLIPBOARD_CHANGE_TOKEN_KEY)
        }

    /** 匿名心跳统计开关（默认开启，用户可在设置页关闭）。 */
    var heartbeatEnabled: Boolean
        get() = settingsSettings.getBoolean(DaoKeys.Settings.HEARTBEAT_ENABLED_KEY, true)
        set(value) = settingsSettings.putBoolean(DaoKeys.Settings.HEARTBEAT_ENABLED_KEY, value)

    /** 上次心跳上报的日期（yyyy-MM-dd），每天每用户最多上报一次。 */
    var heartbeatLastDay: String?
        get() = settingsSettings.getStringOrNull(DaoKeys.Settings.HEARTBEAT_LAST_DAY_KEY)
        set(value) {
            value?.let {
                settingsSettings.putString(DaoKeys.Settings.HEARTBEAT_LAST_DAY_KEY, it)
            } ?: settingsSettings.remove(DaoKeys.Settings.HEARTBEAT_LAST_DAY_KEY)
        }

    /** 随机匿名 ID，不与任何个人信息关联。 */
    var heartbeatAnonId: String?
        get() = settingsSettings.getStringOrNull(DaoKeys.Settings.HEARTBEAT_ANON_ID_KEY)
        set(value) {
            value?.let {
                settingsSettings.putString(DaoKeys.Settings.HEARTBEAT_ANON_ID_KEY, it)
            } ?: settingsSettings.remove(DaoKeys.Settings.HEARTBEAT_ANON_ID_KEY)
        }

    // ---- 等级系统（1.1.01）----
    var levelSystemLevel: Int
        get() = settingsSettings.getIntOrNull(DaoKeys.Settings.LEVEL_SYSTEM_LEVEL_KEY) ?: 1
        set(value) = settingsSettings.putInt(DaoKeys.Settings.LEVEL_SYSTEM_LEVEL_KEY, value)

    var levelSystemExp: Long
        get() = settingsSettings.getLongOrNull(DaoKeys.Settings.LEVEL_SYSTEM_EXP_KEY) ?: 0L
        set(value) = settingsSettings.putLong(DaoKeys.Settings.LEVEL_SYSTEM_EXP_KEY, value)

    var levelSystemVCoins: Int
        get() = settingsSettings.getIntOrNull(DaoKeys.Settings.LEVEL_SYSTEM_V_COINS_KEY) ?: 0
        set(value) = settingsSettings.putInt(DaoKeys.Settings.LEVEL_SYSTEM_V_COINS_KEY, value)

    var levelSystemSignInStreak: Int
        get() = settingsSettings.getIntOrNull(DaoKeys.Settings.LEVEL_SYSTEM_SIGN_IN_STREAK_KEY) ?: 0
        set(value) = settingsSettings.putInt(DaoKeys.Settings.LEVEL_SYSTEM_SIGN_IN_STREAK_KEY, value)

    var levelSystemLastSignInDate: String?
        get() = settingsSettings.getStringOrNull(DaoKeys.Settings.LEVEL_SYSTEM_LAST_SIGN_IN_DATE_KEY)
        set(value) {
            value?.let {
                settingsSettings.putString(DaoKeys.Settings.LEVEL_SYSTEM_LAST_SIGN_IN_DATE_KEY, it)
            } ?: settingsSettings.remove(DaoKeys.Settings.LEVEL_SYSTEM_LAST_SIGN_IN_DATE_KEY)
        }
}
