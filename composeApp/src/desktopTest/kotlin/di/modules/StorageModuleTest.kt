package com.vrcn.app.di.modules

import com.russhwolf.settings.MapSettings
import com.russhwolf.settings.Settings
import com.vrcn.app.AppPlatform
import com.vrcn.app.DesktopAppPlatform
import com.vrcn.app.storage.AccountCacheManager
import com.vrcn.app.storage.FriendActivityCacheStore
import org.koin.core.logger.EmptyLogger
import org.koin.dsl.koinApplication
import org.koin.dsl.module
import kotlin.test.Test
import kotlin.test.assertNotNull

class StorageModuleTest {
    @Test
    fun accountCacheManagerCanBeResolvedFromProductionStorageModule() {
        val application = koinApplication {
            logger(EmptyLogger())
            modules(
                storageModule,
                module {
                    single<Settings.Factory> { InMemorySettingsFactory }
                    single<AppPlatform> { DesktopAppPlatform() }
                    single<FriendActivityCacheStore> { NoOpFriendActivityCacheStore }
                },
            )
        }

        try {
            assertNotNull(application.koin.get<AccountCacheManager>())
        } finally {
            application.close()
        }
    }
}

private data object InMemorySettingsFactory : Settings.Factory {
    override fun create(name: String?): Settings = MapSettings()
}

private data object NoOpFriendActivityCacheStore : FriendActivityCacheStore {
    override suspend fun clearAccount(ownerUserId: String) = Unit

    override suspend fun clearAll() = Unit
}
