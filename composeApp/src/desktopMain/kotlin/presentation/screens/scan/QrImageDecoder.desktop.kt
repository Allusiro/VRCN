package com.vrcn.app.presentation.screens.scan

import androidx.compose.ui.graphics.ImageBitmap

internal actual suspend fun decodeQrBitmap(bitmap: ImageBitmap): List<QrDetection> =
    error("QR image scanning is unavailable on desktop")
