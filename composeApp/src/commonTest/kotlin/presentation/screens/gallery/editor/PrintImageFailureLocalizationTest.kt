package com.vrcn.app.presentation.screens.gallery.editor

import com.vrcn.app.presentation.settings.locale.LocaleStringsEn
import kotlin.test.Test
import kotlin.test.assertEquals

class PrintImageFailureLocalizationTest {
    @Test
    fun desktopRegionDecodeUnavailableUsesPlatformCapabilityMessage() {
        assertEquals(
            LocaleStringsEn.printEditorDesktopRegionDecodeUnavailable,
            PrintImageFailure.DesktopRegionDecodeUnavailable.localizedMessage(LocaleStringsEn),
        )
    }
}
