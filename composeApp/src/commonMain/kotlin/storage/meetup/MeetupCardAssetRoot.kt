package com.vrcn.app.storage.meetup

import com.vrcn.app.AppPlatform
import kotlinx.coroutines.CoroutineDispatcher
import okio.Path

internal expect fun meetupCardAssetRoot(appPlatform: AppPlatform): Path

internal expect val meetupCardAssetIoDispatcher: CoroutineDispatcher
