package com.vrcn.app.service

import com.vrcn.app.core.shared.AppConst
import com.vrcn.app.storage.SettingsDao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.random.Random

/**
 * 匿名心跳统计：App 每次启动时，若当天尚未上报过且用户未关闭，则向统计 Worker 发一次匿名 ping。
 * 只上报随机匿名 ID + 版本号，不收集任何个人信息；可在设置页关闭。
 * Worker 部署前 HEARTBEAT_URL 为空，上报静默跳过（不影响 App 任何功能）。
 */
internal class HeartbeatService(private val settingsDao: SettingsDao) {

    suspend fun pingOnce() {
        if (!settingsDao.heartbeatEnabled) return
        val url = AppConst.HEARTBEAT_URL
        if (url.isBlank()) return
        val today = todayString()
        if (settingsDao.heartbeatLastDay == today) return

        val anonId = settingsDao.heartbeatAnonId ?: run {
            randomAnonId().also { settingsDao.heartbeatAnonId = it }
        }
        settingsDao.heartbeatLastDay = today

        withContext(Dispatchers.Default) {
            runCatching {
                postHeartbeat(url, anonId, AppConst.APP_VERSION)
            }
        }
    }
}

private fun randomAnonId(): String =
    (1..32).joinToString(separator = "") { Random.nextInt(0x10).toString(16) }
