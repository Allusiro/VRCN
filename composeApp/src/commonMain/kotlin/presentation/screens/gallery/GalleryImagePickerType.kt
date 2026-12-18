package com.vrcn.app.presentation.screens.gallery

import io.github.vinceglb.filekit.dialogs.FileKitType

internal expect fun galleryImagePickerType(extensions: List<String>): FileKitType
