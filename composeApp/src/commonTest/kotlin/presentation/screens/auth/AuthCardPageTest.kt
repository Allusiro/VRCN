package com.vrcn.app.presentation.screens.auth

import com.vrcn.app.presentation.screens.auth.data.AuthCardPage
import com.vrcn.app.presentation.screens.auth.data.normalizeVerifyCode
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class AuthCardPageTest {
    @Test
    fun recoveryCodeAcceptsCopiedFormatsAndIsSubmittedAsHyphenatedPair() {
        val page = AuthCardPage.TFACode

        assertEquals("ab12-cd34", page.normalizeVerifyCode("ab12-cd34"))
        assertEquals("ab12-cd34", page.normalizeVerifyCode(" ab12cd34 "))
        assertEquals("ab12-cd34", page.normalizeVerifyCode("ab12 cd34"))

        assertNull(page.normalizeVerifyCode("ab12-cd3"))
        assertNull(page.normalizeVerifyCode("ab12-cd345"))
        assertNull(page.normalizeVerifyCode("ab12_cd34"))
    }
}
