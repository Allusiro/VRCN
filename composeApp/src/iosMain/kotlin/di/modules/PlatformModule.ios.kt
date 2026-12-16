package com.vrcn.app.di.modules

import coil3.PlatformContext
import com.russhwolf.settings.NSUserDefaultsSettings
import com.russhwolf.settings.Settings
import com.vrcn.app.AppPlatform
import com.vrcn.app.IosAppPlatform
import com.vrcn.app.presentation.screens.gallery.editor.IosPlatformImageCodec
import com.vrcn.app.presentation.screens.gallery.editor.PlatformImageCodec
import com.vrcn.app.presentation.notifications.FriendOnlineNotifier
import com.vrcn.app.presentation.notifications.NoOpFriendOnlineNotifier
import com.vrcn.app.presentation.screens.meetup.animation.AnimatedWebpDecoder
import com.vrcn.app.presentation.screens.meetup.animation.SkiaAnimatedWebpDecoder
import com.vrcn.app.storage.DaoKeys
import com.vrcn.app.storage.IosKeychainSecureStorage
import com.vrcn.app.storage.SecureStorage
import org.koin.core.logger.Logger
import org.koin.core.logger.PrintLogger
import org.koin.core.module.Module
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module


actual val platformModule: Module = module {
    singleOf<Logger>(::PrintLogger)
    singleOf<PlatformContext>(PlatformContext::INSTANCE)
    singleOf<Settings.Factory>(NSUserDefaultsSettings::Factory)
    singleOf<AppPlatform>(::IosAppPlatform)
    singleOf(::IosPlatformImageCodec) bind PlatformImageCodec::class
    singleOf(::NoOpFriendOnlineNotifier) bind FriendOnlineNotifier::class
    singleOf(::SkiaAnimatedWebpDecoder) bind AnimatedWebpDecoder::class
    single<SecureStorage> { IosKeychainSecureStorage(DaoKeys.Account.NAME) }
}
