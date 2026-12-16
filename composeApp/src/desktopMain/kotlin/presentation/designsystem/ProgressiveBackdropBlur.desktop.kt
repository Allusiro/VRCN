package com.vrcn.app.presentation.designsystem

internal actual fun supportsProgressiveBackdropBlur(): Boolean =
    !System.getProperty("os.name").startsWith("Windows", ignoreCase = true)
