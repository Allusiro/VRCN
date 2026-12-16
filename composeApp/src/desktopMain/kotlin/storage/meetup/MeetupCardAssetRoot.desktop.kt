package com.vrcn.app.storage.meetup

import com.vrcn.app.AppPlatform
import com.vrcn.app.di.modules.desktopSettingsDirectory
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import okio.Path

internal actual fun meetupCardAssetRoot(appPlatform: AppPlatform): Path =
    desktopSettingsDirectory() / "meetup-card"

internal actual val meetupCardAssetIoDispatcher: CoroutineDispatcher = Dispatchers.IO
