package com.vrcn.app.presentation.compoments

import com.vrcn.app.network.supports.ApiNotice
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ApiNoticePresentationTest {
    @Test
    fun activeApiNoticeSuppressesRegularToastUntilConsumed() {
        assertFalse(shouldAcceptRegularToast(ApiNotice.RateLimited))
        assertTrue(shouldAcceptRegularToast(null))
    }
}
