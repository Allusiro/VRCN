package com.vrcn.app.storage.meetup

import com.vrcn.app.AndroidAppPlatform
import com.vrcn.app.AppPlatform
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import okio.Path
import okio.Path.Companion.toOkioPath

internal actual fun meetupCardAssetRoot(appPlatform: AppPlatform): Path {
    val context = (appPlatform as AndroidAppPlatform).context
    return context.filesDir.toOkioPath() / "meetup-card"
}

internal actual val meetupCardAssetIoDispatcher: CoroutineDispatcher = Dispatchers.IO
