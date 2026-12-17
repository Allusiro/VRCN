package com.vrcn.app

import java.io.IOException
import kotlin.test.Test
import kotlin.test.assertEquals

class UpdateFailureReasonTest {
    @Test
    fun classifiesKnownMessages() {
        assertEquals(UpdateFailureReason.InstallPermission, UpdateFailureReason.from(IllegalStateException("This app is not allowed to install packages")))
        assertEquals(UpdateFailureReason.Identity, UpdateFailureReason.from(IOException("Downloaded APK signature does not match")))
        assertEquals(UpdateFailureReason.Identity, UpdateFailureReason.from(IOException("Downloaded APK version does not match release 1.1.01")))
        assertEquals(UpdateFailureReason.Identity, UpdateFailureReason.from(IOException("Downloaded APK is not newer than the installed version")))
        assertEquals(UpdateFailureReason.CorruptFile, UpdateFailureReason.from(IOException("Downloaded file is not a ZIP archive")))
        assertEquals(UpdateFailureReason.CorruptFile, UpdateFailureReason.from(IOException("Downloaded file is not a valid APK")))
        assertEquals(UpdateFailureReason.CorruptFile, UpdateFailureReason.from(IOException("Downloaded 100 of 200 bytes")))
        assertEquals(UpdateFailureReason.Network, UpdateFailureReason.from(IOException("Download timed out after 180s")))
        assertEquals(UpdateFailureReason.Network, UpdateFailureReason.from(IOException("HTTP 429")))
        assertEquals(UpdateFailureReason.Network, UpdateFailureReason.from(IOException("No APK download source is reachable")))
        assertEquals(UpdateFailureReason.Network, UpdateFailureReason.from(IOException("Every APK download source failed (github.com: HTTP 500; gh-proxy.com: timeout)")))
        assertEquals(UpdateFailureReason.Unknown, UpdateFailureReason.from(IllegalStateException("boom")))
    }
}
