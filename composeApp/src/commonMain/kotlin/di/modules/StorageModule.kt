package com.vrcn.app.di.modules

import com.russhwolf.settings.Settings
import com.vrcn.app.di.supports.PersistentCookiesStorage
import com.vrcn.app.storage.AccountDao
import com.vrcn.app.storage.AccountCacheManager
import com.vrcn.app.storage.DaoKeys
import com.vrcn.app.storage.FavoriteLocalDao
import com.vrcn.app.storage.FavoriteListCacheStore
import com.vrcn.app.storage.FriendActivityCacheStore
import com.vrcn.app.storage.RoomFriendActivityStore
import com.vrcn.app.storage.RoomFavoriteListCacheStore
import com.vrcn.app.storage.SettingsDao
import com.vrcn.app.storage.SecureStorage
import com.vrcn.app.storage.FriendListCacheStore
import com.vrcn.app.storage.FriendNetworkCacheStore
import com.vrcn.app.storage.GroupProfileCacheStore
import com.vrcn.app.storage.InventoryPageCacheStore
import com.vrcn.app.storage.RoomFriendListCacheStore
import com.vrcn.app.storage.RoomFriendNetworkCacheStore
import com.vrcn.app.storage.RoomGroupProfileCacheStore
import com.vrcn.app.storage.RoomInventoryPageCacheStore
import com.vrcn.app.storage.RoomUserProfileCacheStore
import com.vrcn.app.storage.RoomWorldProfileCacheStore
import com.vrcn.app.storage.UserProfileCacheStore
import com.vrcn.app.storage.WorldProfileCacheStore
import com.vrcn.app.storage.buildVrcnDatabase
import com.vrcn.app.storage.meetup.DecorationTemplateCacheDao
import com.vrcn.app.storage.meetup.MeetupCardAssetStore
import com.vrcn.app.storage.meetup.MeetupCardConfigDao
import com.vrcn.app.storage.meetup.meetupCardAssetRoot
import com.vrcn.app.storage.platformVrcnDatabaseBuilder
import io.ktor.client.plugins.cookies.*
import kotlin.time.Clock
import kotlin.time.ExperimentalTime
import okio.FileSystem
import org.koin.core.module.Module
import org.koin.core.module.dsl.singleOf
import org.koin.core.parameter.parametersOf
import org.koin.core.scope.Scope
import org.koin.dsl.bind
import org.koin.dsl.module

@OptIn(ExperimentalTime::class)
private val appClock: () -> Long = { Clock.System.now().toEpochMilliseconds() }

/**
 * 这些缓存迁到 Room 之前分别写在自己的 Settings 域里，其中好友列表与用户资料
 * 能到 MB 级，在 iOS 上会撞到 NSUserDefaults 的 ~4 MB 上限。启动时把旧域整个
 * 清掉释放空间；缓存本身联网后会自动重建。
 */
private fun Scope.purgeLegacySettingsCaches() {
    listOf(
        DaoKeys.UserProfileCache.NAME,
        DaoKeys.FriendListCache.NAME,
        DaoKeys.FriendNetwork.NAME,
        DaoKeys.GroupProfileCache.NAME,
        DaoKeys.WorldProfileCache.NAME,
    ).forEach { name -> get<Settings> { parametersOf(name) }.clear() }
}

internal val storageModule: Module = module {
    factory<Settings> { (name: String) -> get<Settings.Factory>().create(name) }
    single { AccountDao(get { parametersOf(DaoKeys.Account.NAME) }, get<SecureStorage>()) }
    single { SettingsDao(get { parametersOf(DaoKeys.Settings.NAME) }) }
    single { FavoriteLocalDao(get { parametersOf(DaoKeys.FavoriteLocal.NAME) }) }
    single { MeetupCardConfigDao(get { parametersOf(DaoKeys.MeetupCard.NAME) }) }
    single { DecorationTemplateCacheDao(get { parametersOf(DaoKeys.MeetupDecoration.NAME) }) }
    single { MeetupCardAssetStore(FileSystem.SYSTEM, meetupCardAssetRoot(get())) }
    single { buildVrcnDatabase(platformVrcnDatabaseBuilder(get())) }
    single { get<com.vrcn.app.storage.VrcnDatabase>().friendActivityDao() }
    single { get<com.vrcn.app.storage.VrcnDatabase>().cachedBlobDao() }
    single<UserProfileCacheStore> { RoomUserProfileCacheStore(get(), appClock) }
    single<FavoriteListCacheStore> { RoomFavoriteListCacheStore(get(), appClock) }
    single<FriendListCacheStore> { RoomFriendListCacheStore(get(), appClock) }
    single<FriendNetworkCacheStore> { RoomFriendNetworkCacheStore(get(), appClock) }
    single<WorldProfileCacheStore> { RoomWorldProfileCacheStore(get(), appClock) }
    single<GroupProfileCacheStore> { RoomGroupProfileCacheStore(get(), appClock) }
    single<InventoryPageCacheStore> { RoomInventoryPageCacheStore(get(), appClock, get()) }
    singleOf(::RoomFriendActivityStore) bind FriendActivityCacheStore::class
    single { AccountCacheManager(get(), get(), get(), get(), get(), get(), get()).also { purgeLegacySettingsCaches() } }
    singleOf(::PersistentCookiesStorage) bind CookiesStorage::class
}
