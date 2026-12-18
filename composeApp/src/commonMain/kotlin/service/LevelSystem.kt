package com.vrcn.app.service

import com.vrcn.app.storage.SettingsDao

/**
 * 等级系统数据模型 + 本地存储 + 签到逻辑（1.1.01）。
 * 等级 1~60。升级所需经验（用户给的表）：1~9 级每级 100~900，10~19 级每级 1000~9000……
 * 签到：连续签到每天 10经验+1V币，上限 100 天（1000经验+100V币），漏签归零。
 */
internal class LevelSystem(private val settingsDao: SettingsDao) {

    var level: Int
        get() = settingsDao.levelSystemLevel
        set(value) { settingsDao.levelSystemLevel = value }

    var exp: Long
        get() = settingsDao.levelSystemExp
        set(value) { settingsDao.levelSystemExp = value }

    var vCoins: Int
        get() = settingsDao.levelSystemVCoins
        set(value) { settingsDao.levelSystemVCoins = value }

    var signInStreak: Int
        get() = settingsDao.levelSystemSignInStreak
        set(value) { settingsDao.levelSystemSignInStreak = value }

    var lastSignInDate: String?
        get() = settingsDao.levelSystemLastSignInDate
        set(value) { settingsDao.levelSystemLastSignInDate = value }

    /** 升到下一级所需经验（用户给的表）。 */
    fun expToNext(level: Int): Long {
        val tier = if (level < 10) 0 else level / 10
        val start = if (tier == 0) 1 else tier * 10
        val unit = 100L * pow10(tier)
        return minOf(9, level - start + 1).toLong() * unit
    }

    /** 60 级封顶。 */
    fun isMaxLevel(level: Int): Boolean = level >= 60

    /** 今天的本地日期 yyyy-MM-dd。 */
    fun today(): String = localDateToday()

    /** 昨天的本地日期 yyyy-MM-dd。 */
    fun yesterday(): String = localDateYesterday()

    /**
     * 今日签到。返回签到结果（新连续天数、奖励），今天已签过返回 null。
     * 漏签（上次签到不是昨天）连续天数从 1 重新累计；奖励按 min(新连续天数, 100) 天计算。
     */
    fun signInToday(): SignInResult? {
        if (lastSignInDate == today()) return null
        val newStreak = if (lastSignInDate == yesterday()) signInStreak + 1 else 1
        val capped = minOf(newStreak, 100)
        val rewardExp = capped.toLong() * 10
        val rewardCoins = capped
        signInStreak = newStreak
        lastSignInDate = today()
        vCoins += rewardCoins
        addExp(rewardExp)
        return SignInResult(newStreak, rewardExp, rewardCoins)
    }

    /** 加经验并处理升级（经验可跨级累积）。 */
    fun addExp(amount: Long) {
        if (isMaxLevel(level)) return
        var newExp = exp + amount
        var newLevel = level
        while (!isMaxLevel(newLevel) && newExp >= expToNext(newLevel)) {
            newExp -= expToNext(newLevel)
            newLevel++
        }
        if (isMaxLevel(newLevel)) newExp = 0
        exp = newExp
        level = newLevel
    }
}

internal data class SignInResult(
    val newStreak: Int,
    val rewardExp: Long,
    val rewardCoins: Int,
)

private fun pow10(n: Int): Long {
    var r = 1L
    repeat(n) { r *= 10L }
    return r
}
