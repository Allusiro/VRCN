package com.vrcn.app.presentation.screens.gallery

import io.github.vinceglb.filekit.dialogs.FileKitType

internal actual fun galleryImagePickerType(extensions: List<String>): FileKitType =
    FileKitType.File(extensions)
