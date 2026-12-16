package com.vrcn.app.di.modules

import com.russhwolf.settings.Settings
import com.russhwolf.settings.SharedPreferencesSettings
import com.vrcn.app.AndroidAppPlatform
import com.vrcn.app.AppPlatform
import com.vrcn.app.presentation.screens.gallery.editor.AndroidPlatformImageCodec
import com.vrcn.app.presentation.screens.gallery.editor.PlatformImageCodec
import com.vrcn.app.presentation.notifications.AndroidFriendOnlineNotifier
import com.vrcn.app.presentation.notifications.FriendOnlineNotifier
import com.vrcn.app.presentation.screens.meetup.animation.AndroidAnimatedWebpDecoder
import com.vrcn.app.presentation.screens.meetup.animation.AnimatedWebpDecoder
import com.vrcn.app.storage.AndroidSecureStorage
import com.vrcn.app.storage.DaoKeys
import com.vrcn.app.storage.SecureStorage
import org.koin.android.logger.AndroidLogger
import org.koin.core.logger.Logger
import org.koin.core.module.Module
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

actual val platformModule: Module = module {
    singleOf<Logger>(::AndroidLogger)
    singleOf(SharedPreferencesSettings::Factory) bind Settings.Factory::class
    singleOf(::AndroidAppPlatform) bind AppPlatform::class
    singleOf(::AndroidPlatformImageCodec) bind PlatformImageCodec::class
    singleOf(::AndroidFriendOnlineNotifier) bind FriendOnlineNotifier::class
    singleOf(::AndroidAnimatedWebpDecoder) bind AnimatedWebpDecoder::class
    single<SecureStorage> { AndroidSecureStorage(get(), DaoKeys.Account.NAME) }
}
